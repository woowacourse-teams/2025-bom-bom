package me.bombom.api.v1.bomi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.assertj.core.groups.Tuple.tuple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.bomi.domain.Bomi;
import me.bombom.api.v1.bomi.domain.BomiImageRole;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiItemOwnership;
import me.bombom.api.v1.bomi.domain.BomiItemUnlock;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.domain.BomiPose;
import me.bombom.api.v1.bomi.domain.BomiSlot;
import me.bombom.api.v1.bomi.dto.request.CheckNewBomiItemsRequest;
import me.bombom.api.v1.bomi.dto.request.BomiItemsRequest;
import me.bombom.api.v1.bomi.dto.request.UpdateBomiRequest;
import me.bombom.api.v1.bomi.dto.response.BomiItemImageResponse;
import me.bombom.api.v1.bomi.dto.response.BomiItemResponse;
import me.bombom.api.v1.bomi.dto.response.BomiResponse;
import me.bombom.api.v1.bomi.dto.response.BomiUnlockConditionResponse;
import me.bombom.api.v1.bomi.repository.BomiItemOwnershipRepository;
import me.bombom.api.v1.bomi.repository.BomiItemRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockConditionRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockRepository;
import me.bombom.api.v1.bomi.repository.BomiRepository;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * seed 아이템(V39.10.1, V39.10.2)을 그대로 쓴다.
 * 1 남자 헤어 1, 2 남자 헤어 2, 3 미소(기본값), 4 윙크, 5 스웨터, 6 팬츠, 7 구두, 8 VIP 머리띠, 9 메달, 10 망토,
 * 11 여자 헤어 1(기본값), 12 여자 헤어 2, 13 맨몸(항상 깔리는 바탕, 착용 슬롯 아님),
 * 14 줄무늬 티, 15 후드티, 16 하프집업, 17 베이지 반바지, 18 청바지, 19 조거팬츠, 20 초록 운동화
 */
@IntegrationTest
class BomiServiceTest {

    private static final long MALE_HAIR = 1L;
    private static final long FEMALE_HAIR = 11L;
    private static final long SMILE = 3L;
    private static final long WINK = 4L;
    private static final long SWEATER = 5L;
    private static final long PANTS = 6L;
    private static final long SHOES = 7L;
    private static final long MEDAL = 9L;
    private static final long CAPE = 10L;
    private static final long LONG_FEMALE_HAIR = 12L;
    private static final long BODY = 13L;

    @Autowired
    private BomiService bomiService;

    @Autowired
    private BomiRepository bomiRepository;

    @Autowired
    private BomiItemOwnershipRepository bomiItemOwnershipRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BomiItemRepository bomiItemRepository;

    @Autowired
    private BomiItemUnlockRepository bomiItemUnlockRepository;

    @Autowired
    private BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository;

    private Member member;

    // bomi_item은 seed라 테스트 정리 대상이 아니다. 테스트에서 넣은 아이템은 직접 지운다.
    private final List<Long> addedItemIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        member = memberRepository.save(TestFixture.uniqueMemberFixture());
    }

    @AfterEach
    void tearDown() {
        bomiItemRepository.deleteAllById(addedItemIds);
        addedItemIds.clear();
    }

    @Test
    void 카탈로그는_비공개_아이템을_빼고_같은_슬롯_안에서_표시_순서대로_돌려준다() {
        BomiItem first = addHair("가장 앞 헤어", true, 0);
        BomiItem hidden = addHair("숨긴 헤어", false, 2);

        List<BomiItemResponse> items = bomiService.getItems();

        assertSoftly(softly -> {
            softly.assertThat(items).extracting(BomiItemResponse::id).doesNotContain(hidden.getId());
            softly.assertThat(items).filteredOn(item -> item.slot() == BomiSlot.HAIR)
                    .extracting(BomiItemResponse::id)
                    .containsExactly(first.getId(), MALE_HAIR, 2L, FEMALE_HAIR, LONG_FEMALE_HAIR);
        });
    }

    @Test
    void 비공개_아이템을_착용하면_예외가_발생하고_저장하지_않는다() {
        BomiItem hidden = addHair("숨긴 헤어", false, 2);

        assertThatThrownBy(() -> bomiService.updateBomi(member, request(BomiPose.STANDING, hidden.getId(), SMILE, null)))
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.INVALID_INPUT_VALUE);
        assertSoftly(softly -> softly.assertThat(bomiRepository.findByMemberId(member.getId())).isEmpty());
    }

    @Test
    void 카탈로그는_아이템과_포즈별_이미지를_함께_반환한다() {
        List<BomiItemResponse> items = bomiService.getItems();

        BomiItemResponse sweater = items.stream().filter(item -> item.id() == SWEATER).findFirst().orElseThrow();
        BomiItemResponse smile = items.stream().filter(item -> item.id() == SMILE).findFirst().orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(items).hasSize(20);
            softly.assertThat(items).filteredOn(item -> item.slot() == BomiSlot.HAIR)
                    .extracting(BomiItemResponse::id)
                    .containsExactly(MALE_HAIR, 2L, FEMALE_HAIR, LONG_FEMALE_HAIR);
            softly.assertThat(sweater.slot()).isEqualTo(BomiSlot.TOP);
            softly.assertThat(sweater.isBasic()).isTrue();
            softly.assertThat(sweater.isDefault()).isTrue();
            softly.assertThat(sweater.images())
                    .extracting(BomiItemImageResponse::pose, BomiItemImageResponse::zIndex)
                    .containsExactly(
                            tuple(BomiPose.STANDING, 30),
                            tuple(BomiPose.STANDING, 40)
                    );
            softly.assertThat(smile.images()).extracting(BomiItemImageResponse::role)
                    .contains(BomiImageRole.BASE, BomiImageRole.BLINK);
        });
    }

    @Test
    void 맨몸은_기본_아이템으로_모든_레이어보다_아래에_깔린다() {
        List<BomiItemResponse> items = bomiService.getItems();

        BomiItemResponse body = items.stream().filter(item -> item.id() == BODY).findFirst().orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(body.slot()).isEqualTo(BomiSlot.BODY);
            softly.assertThat(body.isBasic()).isTrue();
            softly.assertThat(body.isDefault()).isTrue();
            softly.assertThat(body.images())
                    .extracting(BomiItemImageResponse::pose, BomiItemImageResponse::zIndex)
                    .containsExactly(tuple(BomiPose.STANDING, 7));
        });
    }

    @Test
    void 긴_머리_헤어는_뒷머리를_가장_아래에_깔고_앞머리를_헤어_높이에_둔다() {
        List<BomiItemResponse> items = bomiService.getItems();

        BomiItemResponse longHair = items.stream().filter(item -> item.id() == LONG_FEMALE_HAIR).findFirst().orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(longHair.slot()).isEqualTo(BomiSlot.HAIR);
            softly.assertThat(longHair.isBasic()).isTrue();
            softly.assertThat(longHair.isDefault()).isFalse();
            softly.assertThat(longHair.images())
                    .extracting(BomiItemImageResponse::pose, BomiItemImageResponse::zIndex)
                    .containsExactly(
                            tuple(BomiPose.STANDING, 5),
                            tuple(BomiPose.STANDING, 50)
                    );
        });
    }

    @Test
    void 봄이_행이_없으면_기본_모습을_반환하고_행을_만들지_않는다() {
        BomiResponse response = bomiService.getBomi(member);

        assertSoftly(softly -> {
            softly.assertThat(response.pose()).isEqualTo(BomiPose.STANDING);
            softly.assertThat(response.items().hair()).isEqualTo(FEMALE_HAIR);
            softly.assertThat(response.items().face()).isEqualTo(SMILE);
            softly.assertThat(response.items().top()).isEqualTo(SWEATER);
            softly.assertThat(response.items().bottom()).isEqualTo(PANTS);
            softly.assertThat(response.items().shoes()).isEqualTo(SHOES);
            softly.assertThat(response.items().head()).isNull();
            softly.assertThat(response.items().neck()).isNull();
            softly.assertThat(response.items().back()).isNull();
            softly.assertThat(response.ownedItemIds()).isEmpty();
            softly.assertThat(bomiRepository.count()).isZero();
        });
    }

    @Test
    void 처음_저장하면_봄이_행이_생성된다() {
        bomiService.updateBomi(member, request(BomiPose.STANDING, MALE_HAIR, WINK, null));

        Bomi bomi = bomiRepository.findByMemberId(member.getId()).orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(bomi.getLook().getPose()).isEqualTo(BomiPose.STANDING);
            softly.assertThat(bomi.getLook().getHairItemId()).isEqualTo(MALE_HAIR);
            softly.assertThat(bomi.getLook().getFaceItemId()).isEqualTo(WINK);
            softly.assertThat(bomi.getLook().getNeckItemId()).isNull();
            softly.assertThat(bomi.getCreatedAt()).isNotNull();
            softly.assertThat(bomi.getUpdatedAt()).isNotNull();
        });
    }

    @Test
    void 이미_저장했으면_값을_수정한다() {
        bomiService.updateBomi(member, request(BomiPose.STANDING, MALE_HAIR, WINK, null));

        bomiService.updateBomi(member, request(BomiPose.STANDING, FEMALE_HAIR, SMILE, null));

        List<Bomi> bomis = bomiRepository.findAll();
        assertSoftly(softly -> {
            softly.assertThat(bomis).hasSize(1);
            softly.assertThat(bomis.getFirst().getLook().getPose()).isEqualTo(BomiPose.STANDING);
            softly.assertThat(bomis.getFirst().getLook().getHairItemId()).isEqualTo(FEMALE_HAIR);
        });
    }

    @Test
    void 보유한_아이템을_착용하고_보유_목록을_함께_반환한다() {
        own(CAPE);
        own(MEDAL);

        bomiService.updateBomi(member, request(BomiPose.STANDING, FEMALE_HAIR, SMILE, MEDAL));
        BomiResponse response = bomiService.getBomi(member);

        assertSoftly(softly -> {
            softly.assertThat(response.items().neck()).isEqualTo(MEDAL);
            softly.assertThat(response.ownedItemIds()).containsExactly(MEDAL, CAPE);
        });
    }

    @Test
    void 보유하지_않은_아이템을_착용하면_예외가_발생하고_저장하지_않는다() {
        UpdateBomiRequest request = request(BomiPose.STANDING, FEMALE_HAIR, SMILE, MEDAL);

        assertSoftly(softly -> {
            softly.assertThatThrownBy(() -> bomiService.updateBomi(member, request))
                    .isInstanceOf(CIllegalArgumentException.class)
                    .extracting("errorDetail")
                    .isEqualTo(ErrorDetail.FORBIDDEN_RESOURCE);
            softly.assertThat(bomiRepository.count()).isZero();
        });
    }

    @Test
    void 동시에_첫_저장해도_실패하지_않고_행은_하나만_생긴다() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());

        for (int index = 0; index < threadCount; index++) {
            executor.submit(() -> {
                try {
                    ready.countDown();
                    start.await();
                    bomiService.updateBomi(member, request(BomiPose.STANDING, MALE_HAIR, WINK, null));
                } catch (Throwable e) {
                    failures.add(e);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        boolean isFinished = done.await(10, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertSoftly(softly -> {
            softly.assertThat(isFinished).isTrue();
            softly.assertThat(failures).isEmpty();
            softly.assertThat(bomiRepository.count()).isEqualTo(1);
        });
    }

    @Test
    void 회원의_봄이와_보유_아이템과_해금_기록을_모두_삭제하고_다른_회원의_봄이는_남긴다() {
        Member other = memberRepository.save(TestFixture.uniqueMemberFixture());
        own(CAPE);
        bomiItemUnlockRepository.save(BomiItemUnlock.builder().memberId(member.getId()).itemId(CAPE).build());
        bomiService.updateBomi(member, request(BomiPose.STANDING, FEMALE_HAIR, SMILE, null));
        bomiService.updateBomi(other, request(BomiPose.STANDING, FEMALE_HAIR, SMILE, null));

        bomiService.deleteAllByMemberId(member.getId());

        assertSoftly(softly -> {
            softly.assertThat(bomiRepository.findByMemberId(member.getId())).isEmpty();
            softly.assertThat(bomiRepository.findByMemberId(other.getId())).isPresent();
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(member.getId())).isEmpty();
            softly.assertThat(bomiItemUnlockRepository.findAll())
                    .extracting(BomiItemUnlock::getMemberId)
                    .doesNotContain(member.getId());
        });
    }

    @Test
    void 여러_회원의_봄이를_한_번에_조회하고_저장한_적_없는_회원은_기본_모습으로_채운다() {
        Member other = memberRepository.save(TestFixture.uniqueMemberFixture());
        bomiService.updateBomi(member, request(BomiPose.STANDING, MALE_HAIR, WINK, null));

        Map<Long, BomiLook> looks = bomiService.findLooks(List.of(member.getId(), other.getId()));

        assertSoftly(softly -> {
            softly.assertThat(looks).containsOnlyKeys(member.getId(), other.getId());
            softly.assertThat(looks.get(member.getId()).getHairItemId()).isEqualTo(MALE_HAIR);
            softly.assertThat(looks.get(other.getId()).getPose()).isEqualTo(BomiPose.STANDING);
            softly.assertThat(looks.get(other.getId()).getHairItemId()).isEqualTo(FEMALE_HAIR);
        });
    }

    @Test
    void 회원_목록이_비어_있으면_빈_결과를_돌려준다() {
        assertSoftly(softly -> softly.assertThat(bomiService.findLooks(List.of())).isEmpty());
    }

    @Test
    void 카탈로그는_해금_조건이_있는_아이템에만_조건을_담는다() {
        bomiItemUnlockConditionRepository.save(BomiItemUnlockCondition.builder()
                .itemId(CAPE)
                .type(BomiUnlockType.CHALLENGE_COMPLETE)
                .threshold(1)
                .build());

        List<BomiItemResponse> items = bomiService.getItems();

        assertSoftly(softly -> {
            softly.assertThat(items).filteredOn(item -> item.id() == CAPE)
                    .extracting(BomiItemResponse::unlockCondition)
                    .containsExactly(new BomiUnlockConditionResponse(BomiUnlockType.CHALLENGE_COMPLETE, 1));
            softly.assertThat(items).filteredOn(item -> item.id() != CAPE)
                    .extracting(BomiItemResponse::unlockCondition)
                    .containsOnlyNulls();
        });
    }

    @Test
    void 새_아이템은_확인하지_않은_내_공개_보유_아이템만_돌려준다() {
        Member other = memberRepository.save(TestFixture.uniqueMemberFixture());
        BomiItem hidden = addHair("숨긴 헤어", false, 2);
        own(CAPE);
        own(MEDAL);
        own(hidden.getId());
        bomiItemOwnershipRepository.save(BomiItemOwnership.builder().memberId(other.getId()).itemId(LONG_FEMALE_HAIR).build());
        bomiService.checkNewItems(member, new CheckNewBomiItemsRequest(List.of(MEDAL)));

        List<Long> itemIds = bomiService.getNewItems(member).itemIds();

        assertThat(itemIds).containsExactly(CAPE);
    }

    @Test
    void 확인_처리는_내_보유_아이템에만_적용된다() {
        Member other = memberRepository.save(TestFixture.uniqueMemberFixture());
        own(CAPE);
        bomiItemOwnershipRepository.save(BomiItemOwnership.builder().memberId(other.getId()).itemId(CAPE).build());

        bomiService.checkNewItems(member, new CheckNewBomiItemsRequest(List.of(CAPE)));

        assertSoftly(softly -> {
            softly.assertThat(bomiService.getNewItems(member).itemIds()).isEmpty();
            softly.assertThat(bomiService.getNewItems(other).itemIds()).containsExactly(CAPE);
        });
    }

    private void own(long itemId) {
        bomiItemOwnershipRepository.save(BomiItemOwnership.builder()
                .memberId(member.getId())
                .itemId(itemId)
                .build());
    }

    private static UpdateBomiRequest request(BomiPose pose, long hair, long face, Long neck) {
        return new UpdateBomiRequest(pose, new BomiItemsRequest(hair, face, SWEATER, PANTS, SHOES, null, neck, null));
    }

    private BomiItem addHair(String name, boolean isVisible, int displayOrder) {
        BomiItem item = bomiItemRepository.save(BomiItem.builder()
                .name(name)
                .slot(BomiSlot.HAIR)
                .isBasic(true)
                .isDefault(false)
                .isVisible(isVisible)
                .displayOrder(displayOrder)
                .build());
        addedItemIds.add(item.getId());
        return item;
    }
}
