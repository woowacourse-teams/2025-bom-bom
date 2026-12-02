package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LiteracyQuizNicknameResponse(

        @Schema(description = "등록한 뒤 순위", requiredMode = RequiredMode.REQUIRED)
        int rank
) {
}
