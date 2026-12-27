package me.bombom.api.v1.bomi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotNull;

public record BomiItemsRequest(

        @NotNull
        @Schema(description = "헤어 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long hair,

        @NotNull
        @Schema(description = "표정 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long face,

        @NotNull
        @Schema(description = "상의 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long top,

        @NotNull
        @Schema(description = "하의 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long bottom,

        @NotNull
        @Schema(description = "신발 아이템 id", requiredMode = RequiredMode.REQUIRED)
        Long shoes,

        @Schema(description = "머리 악세서리 아이템 id. null이면 미착용", nullable = true)
        Long head,

        @Schema(description = "목 악세서리 아이템 id. null이면 미착용", nullable = true)
        Long neck,

        @Schema(description = "등 악세서리 아이템 id. null이면 미착용", nullable = true)
        Long back
) {
}
