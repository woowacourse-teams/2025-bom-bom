package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import java.util.List;

public record NewBomiItemsResponse(

        @Schema(description = "아직 확인하지 않은 새 아이템 id. 공개 아이템만 담는다", requiredMode = RequiredMode.REQUIRED)
        List<Long> itemIds
) {
}
