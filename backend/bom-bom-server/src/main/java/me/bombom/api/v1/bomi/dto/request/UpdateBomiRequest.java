package me.bombom.api.v1.bomi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.domain.BomiPose;

public record UpdateBomiRequest(

        @NotNull
        @Schema(description = "포즈", requiredMode = RequiredMode.REQUIRED)
        BomiPose pose,

        @NotNull
        @Valid
        @Schema(description = "슬롯별 착용 아이템 id", requiredMode = RequiredMode.REQUIRED)
        BomiItemsRequest items
) {

    public BomiLook toLook() {
        return BomiLook.builder()
                .pose(pose)
                .hairItemId(items.hair())
                .faceItemId(items.face())
                .topItemId(items.top())
                .bottomItemId(items.bottom())
                .shoesItemId(items.shoes())
                .headItemId(items.head())
                .neckItemId(items.neck())
                .backItemId(items.back())
                .build();
    }
}
