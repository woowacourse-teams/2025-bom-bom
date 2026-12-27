package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import me.bombom.api.v1.bomi.domain.BomiImageRole;
import me.bombom.api.v1.bomi.domain.BomiItemImage;
import me.bombom.api.v1.bomi.domain.BomiPose;

public record BomiItemImageResponse(

        @Schema(description = "포즈", requiredMode = RequiredMode.REQUIRED)
        BomiPose pose,

        @Schema(description = "BASE는 항상 겹치고, BLINK는 눈을 깜빡이는 순간에만 잠깐 보인다", requiredMode = RequiredMode.REQUIRED)
        BomiImageRole role,

        @Schema(description = "900x1230 투명 AVIF 레이어 이미지 URL", requiredMode = RequiredMode.REQUIRED)
        String imageUrl,

        @Schema(description = "겹치는 순서. 작은 값부터 아래에 그린다", requiredMode = RequiredMode.REQUIRED)
        int zIndex
) {

    public static BomiItemImageResponse from(BomiItemImage image) {
        return new BomiItemImageResponse(image.getPose(), image.getRole(), image.getImageUrl(), image.getZIndex());
    }
}
