package me.bombom.api.v1.bomi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

/**
 * 봄이의 모습: 포즈와 슬롯별로 착용한 아이템 id. 필수 슬롯은 비어 있을 수 없다.
 * 아이템이 실제로 있는지, 슬롯이 맞는지, 보유했는지는 BomiCatalog가 검사한다.
 */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomiLook {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BomiPose pose;

    @Column(nullable = false)
    private Long hairItemId;

    @Column(nullable = false)
    private Long faceItemId;

    @Column(nullable = false)
    private Long topItemId;

    @Column(nullable = false)
    private Long bottomItemId;

    @Column(nullable = false)
    private Long shoesItemId;

    private Long headItemId;

    private Long neckItemId;

    private Long backItemId;

    @Builder
    public BomiLook(
            BomiPose pose,
            Long hairItemId,
            Long faceItemId,
            Long topItemId,
            Long bottomItemId,
            Long shoesItemId,
            Long headItemId,
            Long neckItemId,
            Long backItemId
    ) {
        this.pose = pose;
        this.hairItemId = hairItemId;
        this.faceItemId = faceItemId;
        this.topItemId = topItemId;
        this.bottomItemId = bottomItemId;
        this.shoesItemId = shoesItemId;
        this.headItemId = headItemId;
        this.neckItemId = neckItemId;
        this.backItemId = backItemId;
        validateRequired();
    }

    public static BomiLook of(BomiPose pose, Map<BomiSlot, Long> itemIds) {
        return BomiLook.builder()
                .pose(pose)
                .hairItemId(itemIds.get(BomiSlot.HAIR))
                .faceItemId(itemIds.get(BomiSlot.FACE))
                .topItemId(itemIds.get(BomiSlot.TOP))
                .bottomItemId(itemIds.get(BomiSlot.BOTTOM))
                .shoesItemId(itemIds.get(BomiSlot.SHOES))
                .headItemId(itemIds.get(BomiSlot.HEAD))
                .neckItemId(itemIds.get(BomiSlot.NECK))
                .backItemId(itemIds.get(BomiSlot.BACK))
                .build();
    }

    public Long itemIdOf(BomiSlot slot) {
        return switch (slot) {
            case HAIR -> hairItemId;
            case FACE -> faceItemId;
            case TOP -> topItemId;
            case BOTTOM -> bottomItemId;
            case SHOES -> shoesItemId;
            case HEAD -> headItemId;
            case NECK -> neckItemId;
            case BACK -> backItemId;
            case BODY -> null;
        };
    }

    /**
     * 비어 있지 않은 착용 슬롯의 아이템 id를 슬롯 선언 순서대로 돌려준다.
     */
    public Map<BomiSlot, Long> equippedItemIds() {
        Map<BomiSlot, Long> equipped = new EnumMap<>(BomiSlot.class);
        for (BomiSlot slot : BomiSlot.values()) {
            Long itemId = itemIdOf(slot);
            if (itemId != null) {
                equipped.put(slot, itemId);
            }
        }
        return Collections.unmodifiableMap(equipped);
    }

    private void validateRequired() {
        if (pose == null) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                    .addContext("reason", "포즈가 비어 있습니다");
        }
        for (BomiSlot slot : BomiSlot.values()) {
            if (slot.isRequired() && itemIdOf(slot) == null) {
                throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                        .addContext("emptyRequiredSlot", slot);
            }
        }
    }
}
