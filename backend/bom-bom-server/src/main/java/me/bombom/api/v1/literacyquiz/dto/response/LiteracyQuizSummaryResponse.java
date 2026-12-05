package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LiteracyQuizSummaryResponse(

        @Schema(
                description = "제출을 마친 순위 대상 시도 수. 결과·랭킹 화면의 \"N명 중\"과 같은 값",
                requiredMode = RequiredMode.REQUIRED
        )
        long participantCount,

        @Schema(
                description = "한 번이라도 시작한 사람 수(숨기지 않은 순위 대상 시도 수, 제출 여부 무관). 시작 화면의 응시 인원",
                requiredMode = RequiredMode.REQUIRED
        )
        long challengerCount,

        @Schema(description = "닉네임을 등록한 1등. 없으면 null")
        LiteracyQuizRecordResponse topRanker
) {
}
