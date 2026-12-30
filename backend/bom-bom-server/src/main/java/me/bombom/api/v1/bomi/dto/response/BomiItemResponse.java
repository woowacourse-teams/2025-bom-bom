package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiItemImage;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiSlot;

public record BomiItemResponse(

        @Schema(description = "아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long id,

        @Schema(description = "아이템 이름", requiredMode = RequiredMode.REQUIRED)
        String name,

        @Schema(description = "착용 슬롯", requiredMode = RequiredMode.REQUIRED)
        BomiSlot slot,

        @Schema(description = "모든 회원이 가진 아이템인지. 아니면 ownedItemIds에 있어야 착용할 수 있다", requiredMode = RequiredMode.REQUIRED)
        boolean isBasic,

        @Schema(description = "꾸민 적 없는 회원에게 보여 주는 아이템인지", requiredMode = RequiredMode.REQUIRED)
        boolean isDefault,

        @Schema(description = "포즈별 레이어 이미지", requiredMode = RequiredMode.REQUIRED)
        List<BomiItemImageResponse> images,

        @Schema(description = "해금 조건. 없으면 null", requiredMode = RequiredMode.NOT_REQUIRED, nullable = true)
        BomiUnlockConditionResponse unlockCondition
) {

    public static BomiItemResponse of(BomiItem item, List<BomiItemImage> images, BomiItemUnlockCondition condition) {
        return new BomiItemResponse(
                item.getId(),
                item.getName(),
                item.getSlot(),
                item.isBasic(),
                item.isDefault(),
                images.stream()
                        .map(BomiItemImageResponse::from)
                        .toList(),
                condition == null ? null : BomiUnlockConditionResponse.from(condition)
        );
    }
}
