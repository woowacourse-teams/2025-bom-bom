package me.bombom.api.v1.bomi.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import me.bombom.api.v1.bomi.domain.BomiCatalog;
import me.bombom.api.v1.bomi.domain.BomiImageRole;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiItemImage;
import me.bombom.api.v1.bomi.domain.BomiPose;
import me.bombom.api.v1.bomi.domain.BomiSlot;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 봄이 아이템 seed(V39.10.1, V39.10.2)가 서비스가 기대하는 규칙을 지키는지 확인한다.
 * 어드민에서 아이템을 추가할 때도 같은 규칙을 지켜야 한다.
 */
@IntegrationTest
class BomiSeedTest {

    @Autowired
    private BomiItemRepository bomiItemRepository;

    @Autowired
    private BomiItemImageRepository bomiItemImageRepository;

    @Test
    void 필수_슬롯마다_기본_아이템이_정확히_하나다() {
        List<BomiItem> items = bomiItemRepository.findAll();

        assertThatCode(() -> new BomiCatalog(items).defaultLook()).doesNotThrowAnyException();
    }

    @Test
    void 같은_슬롯_안에서_표시_순서가_겹치지_않는다() {
        Map<BomiSlot, List<Integer>> ordersBySlot = bomiItemRepository.findAll().stream()
                .collect(Collectors.groupingBy(BomiItem::getSlot,
                        Collectors.mapping(BomiItem::getDisplayOrder, Collectors.toList())));

        assertThat(ordersBySlot.values()).allSatisfy(orders -> assertThat(orders).doesNotHaveDuplicates());
    }

    @Test
    void seed_아이템은_모두_공개돼_있다() {
        assertThat(bomiItemRepository.findAll()).allMatch(BomiItem::isVisible);
    }

    @Test
    void 맨몸_기본_아이템이_정확히_하나다() {
        List<BomiItem> bodies = bomiItemRepository.findAll().stream()
                .filter(item -> item.getSlot() == BomiSlot.BODY && item.isDefault())
                .toList();

        assertThat(bodies).hasSize(1);
    }

    @Test
    void 모든_아이템이_모든_포즈의_기본_이미지를_가진다() {
        List<BomiItem> items = bomiItemRepository.findAll();
        Map<Long, Set<BomiPose>> basePosesByItemId = bomiItemImageRepository.findAll().stream()
                .filter(image -> image.getRole() == BomiImageRole.BASE)
                .collect(Collectors.groupingBy(BomiItemImage::getItemId,
                        Collectors.mapping(BomiItemImage::getPose, Collectors.toSet())));

        assertThat(items).allSatisfy(item ->
                assertThat(basePosesByItemId.get(item.getId())).containsExactlyInAnyOrder(BomiPose.values()));
    }
}
