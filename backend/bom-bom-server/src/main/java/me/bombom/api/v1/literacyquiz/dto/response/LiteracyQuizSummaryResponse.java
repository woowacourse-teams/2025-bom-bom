package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LiteracyQuizSummaryResponse(

        @Schema(description = "제출을 마친 순위 대상 시도 수", requiredMode = RequiredMode.REQUIRED)
        long participantCount,

        @Schema(description = "닉네임을 등록한 1등. 없으면 null")
        LiteracyQuizRecordResponse topRanker
) {
}
