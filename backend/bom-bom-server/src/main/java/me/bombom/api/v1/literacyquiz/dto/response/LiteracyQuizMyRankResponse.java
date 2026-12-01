package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LiteracyQuizMyRankResponse(

        @Schema(description = "순위. 닉네임이 없으면 등록했을 때의 순위", requiredMode = RequiredMode.REQUIRED)
        int rank,

        String nickname,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int correctCount,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int elapsedSeconds
) {
}
