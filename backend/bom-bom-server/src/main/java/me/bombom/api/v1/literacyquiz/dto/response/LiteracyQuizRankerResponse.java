package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LiteracyQuizRankerResponse(

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int rank,

        @Schema(description = "닉네임. 아직 등록하지 않은 내 기록이면 null")
        String nickname,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int correctCount,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int elapsedSeconds,

        @Schema(description = "조회한 attemptCode의 기록인지", requiredMode = RequiredMode.REQUIRED)
        boolean me
) {
}
