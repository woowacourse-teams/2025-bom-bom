package me.bombom.api.v1.bomi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CheckNewBomiItemsRequest(

        @NotEmpty
        @Schema(description = "확인 처리할 아이템 id. 내가 보유하지 않은 id는 무시한다", requiredMode = RequiredMode.REQUIRED)
        List<@NotNull Long> itemIds
) {
}
