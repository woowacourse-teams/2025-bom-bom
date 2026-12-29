package me.bombom.api.v1.bomi.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiSlot;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * seed 아이템 10(망토)은 공개 특별 아이템이다.
 */
@IntegrationTest
class BomiItemUnlockConditionRepositoryTest {

    private static final long CAPE = 10L;

    @Autowired
    private BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository;

    @Autowired
    private BomiItemRepository bomiItemRepository;

    // bomi_item은 seed라 테스트 정리 대상이 아니다. 테스트에서 넣은 아이템은 직접 지운다.
    private final List<Long> addedItemIds = new ArrayList<>();

    @AfterEach
    void tearDown() {
        bomiItemRepository.deleteAllById(addedItemIds);
        addedItemIds.clear();
    }

    @Test
    void 종류별_조건은_공개_아이템의_조건만_돌려준다() {
        BomiItem hidden = addHiddenItem();
        bomiItemUnlockConditionRepository.save(condition(CAPE));
        bomiItemUnlockConditionRepository.save(condition(hidden.getId()));

        List<BomiItemUnlockCondition> conditions =
                bomiItemUnlockConditionRepository.findAllOfVisibleItemsByType(BomiUnlockType.STREAK_DAYS);
        List<BomiItemUnlockCondition> otherType =
                bomiItemUnlockConditionRepository.findAllOfVisibleItemsByType(BomiUnlockType.CHALLENGE_JOIN);

        assertThat(conditions).extracting(BomiItemUnlockCondition::getItemId).containsExactly(CAPE);
        assertThat(otherType).isEmpty();
    }

    private BomiItemUnlockCondition condition(Long itemId) {
        return BomiItemUnlockCondition.builder()
                .itemId(itemId)
                .type(BomiUnlockType.STREAK_DAYS)
                .threshold(1)
                .build();
    }

    private BomiItem addHiddenItem() {
        BomiItem item = bomiItemRepository.save(BomiItem.builder()
                .name("숨긴 망토")
                .slot(BomiSlot.BACK)
                .isBasic(false)
                .isDefault(false)
                .isVisible(false)
                .displayOrder(99)
                .build());
        addedItemIds.add(item.getId());
        return item;
    }
}
