package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import me.bombom.api.v1.bomi.domain.BomiLook;

public record BomiItemsResponse(

        @Schema(description = "헤어 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long hair,

        @Schema(description = "표정 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long face,

        @Schema(description = "상의 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long top,

        @Schema(description = "하의 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long bottom,

        @Schema(description = "신발 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long shoes,

        @Schema(description = "머리 악세서리 아이템 id. null이면 미착용", nullable = true, requiredMode = RequiredMode.REQUIRED)
        Long head,

        @Schema(description = "목 악세서리 아이템 id. null이면 미착용", nullable = true, requiredMode = RequiredMode.REQUIRED)
        Long neck,

        @Schema(description = "등 악세서리 아이템 id. null이면 미착용", nullable = true, requiredMode = RequiredMode.REQUIRED)
        Long back
) {

    public static BomiItemsResponse from(BomiLook look) {
        return new BomiItemsResponse(
                look.getHairItemId(),
                look.getFaceItemId(),
                look.getTopItemId(),
                look.getBottomItemId(),
                look.getShoesItemId(),
                look.getHeadItemId(),
                look.getNeckItemId(),
                look.getBackItemId()
        );
    }
}
