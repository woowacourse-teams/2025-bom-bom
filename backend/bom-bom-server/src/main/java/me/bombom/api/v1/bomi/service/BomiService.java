package me.bombom.api.v1.bomi.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.bomi.domain.Bomi;
import me.bombom.api.v1.bomi.domain.BomiCatalog;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiItemImage;
import me.bombom.api.v1.bomi.domain.BomiItemOwnership;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.dto.request.CheckNewBomiItemsRequest;
import me.bombom.api.v1.bomi.dto.request.UpdateBomiRequest;
import me.bombom.api.v1.bomi.dto.response.BomiItemResponse;
import me.bombom.api.v1.bomi.dto.response.BomiResponse;
import me.bombom.api.v1.bomi.dto.response.NewBomiItemsResponse;
import me.bombom.api.v1.bomi.repository.BomiItemImageRepository;
import me.bombom.api.v1.bomi.repository.BomiItemOwnershipRepository;
import me.bombom.api.v1.bomi.repository.BomiItemRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockConditionRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockRepository;
import me.bombom.api.v1.bomi.repository.BomiRepository;
import me.bombom.api.v1.common.exception.CServerErrorException;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BomiService {

    /** 포즈 선언 순서, 그다음 겹치는 순서, 그다음 쓰임(BASE, BLINK) 순으로 이미지를 정렬한다. */
    private static final Comparator<BomiItemImage> IMAGE_ORDER = Comparator
            .comparing(BomiItemImage::getPose)
            .thenComparingInt(BomiItemImage::getZIndex)
            .thenComparing(BomiItemImage::getRole);

    private final BomiRepository bomiRepository;
    private final BomiItemRepository bomiItemRepository;
    private final BomiItemImageRepository bomiItemImageRepository;
    private final BomiItemOwnershipRepository bomiItemOwnershipRepository;
    private final BomiItemUnlockRepository bomiItemUnlockRepository;
    private final BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository;
    private final Clock clock;

    /**
     * 공개 아이템과 포즈별 이미지를 표시 순서대로 돌려준다. 아이템과 이미지를 각각 한 번씩 읽어 메모리에서 묶는다.
     * 비공개 아이템은 비공개로 바꿀 때 입고 있던 회원을 모두 갈아입히므로, 회원 봄이를 그리는 데에도 필요 없다.
     */
    public List<BomiItemResponse> getItems() {
        List<BomiItem> items = bomiItemRepository.findAllByIsVisibleTrueOrderByDisplayOrderAscIdAsc();
        Map<Long, List<BomiItemImage>> imagesByItemId = bomiItemImageRepository.findAll().stream()
                .sorted(IMAGE_ORDER)
                .collect(Collectors.groupingBy(BomiItemImage::getItemId));
        Map<Long, BomiItemUnlockCondition> conditionsByItemId = bomiItemUnlockConditionRepository.findAll().stream()
                .collect(Collectors.toMap(BomiItemUnlockCondition::getItemId, Function.identity()));
        return items.stream()
                .map(item -> BomiItemResponse.of(
                        item,
                        imagesByItemId.getOrDefault(item.getId(), List.of()),
                        conditionsByItemId.get(item.getId())
                ))
                .toList();
    }

    /**
     * 저장한 모습. 저장한 적 없으면 카탈로그의 기본 모습을 돌려주고 행은 만들지 않는다.
     */
    public BomiResponse getBomi(Member member) {
        BomiLook look = bomiRepository.findByMemberId(member.getId())
                .map(Bomi::getLook)
                .orElseGet(() -> loadCatalog().defaultLook());
        return BomiResponse.of(look, findOwnedItemIds(member.getId()));
    }

    /**
     * 여러 회원의 봄이 모습. 랭킹처럼 회원 목록을 그릴 때 쓴다.
     * 저장한 적 없는 회원은 기본 모습으로 채운다. 봄이를 한 번에 읽고, 기본 모습이 필요할 때만 카탈로그를 한 번 더 읽는다.
     * 카탈로그 데이터 오류로 기본 모습을 만들 수 없으면, 봄이 때문에 목록 전체가 실패하지 않도록 로그만 남기고
     * 저장한 적 없는 회원을 결과에서 뺀다. 이 회원의 응답 bomi는 null이 되고 클라이언트가 기본 그림으로 그린다.
     */
    public Map<Long, BomiLook> findLooks(Collection<Long> memberIds) {
        Map<Long, BomiLook> looks = new HashMap<>();
        if (memberIds.isEmpty()) {
            return looks;
        }
        bomiRepository.findAllByMemberIdIn(memberIds)
                .forEach(bomi -> looks.put(bomi.getMemberId(), bomi.getLook()));
        long distinctMemberCount = memberIds.stream()
                .distinct()
                .count();
        if (looks.size() < distinctMemberCount) {
            fillDefaultLooks(looks, memberIds);
        }
        return looks;
    }

    @Transactional
    public void updateBomi(Member member, UpdateBomiRequest request) {
        BomiLook look = request.toLook();
        loadCatalog().validate(member.getId(), look, new HashSet<>(findOwnedItemIds(member.getId())));
        bomiRepository.upsert(member.getId(), look, LocalDateTime.now(clock));
    }

    public NewBomiItemsResponse getNewItems(Member member) {
        return new NewBomiItemsResponse(
                bomiItemOwnershipRepository.findNewVisibleItemIds(member.getId()));
    }

    @Transactional
    public void checkNewItems(Member member, CheckNewBomiItemsRequest request) {
        bomiItemOwnershipRepository.markChecked(member.getId(), request.itemIds(), LocalDateTime.now(clock));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deleteAllByMemberId(Long memberId) {
        bomiRepository.bulkDeleteAllByMemberId(memberId);
        bomiItemOwnershipRepository.bulkDeleteAllByMemberId(memberId);
        bomiItemUnlockRepository.bulkDeleteAllByMemberId(memberId);
    }

    private void fillDefaultLooks(Map<Long, BomiLook> looks, Collection<Long> memberIds) {
        try {
            BomiLook defaultLook = loadCatalog().defaultLook();
            memberIds.forEach(memberId -> looks.putIfAbsent(memberId, defaultLook));
        } catch (CServerErrorException e) {
            log.error("봄이 기본 모습을 만들 수 없어 저장한 적 없는 회원의 봄이를 비웁니다 - context={}", e.getContext(), e);
        }
    }

    /**
     * TODO: 아이템이 수백 개 이상으로 늘면 요청마다 카탈로그 전체(getItems는 이미지까지)를 읽지 않도록 바꾼다.
     */
    private BomiCatalog loadCatalog() {
        return new BomiCatalog(bomiItemRepository.findAll());
    }

    private List<Long> findOwnedItemIds(Long memberId) {
        return bomiItemOwnershipRepository.findAllByMemberId(memberId).stream()
                .map(BomiItemOwnership::getItemId)
                .sorted()
                .toList();
    }
}
