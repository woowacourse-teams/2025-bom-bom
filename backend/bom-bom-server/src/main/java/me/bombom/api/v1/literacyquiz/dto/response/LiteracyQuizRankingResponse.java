package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LiteracyQuizRankingResponse(

        @Schema(description = "제출을 마친 순위 대상 시도 수", requiredMode = RequiredMode.REQUIRED)
        long participantCount,

        @Schema(description = "20위까지")
        @NotNull
        List<LiteracyQuizRankerResponse> top,

        @Schema(description = "attemptCode가 제출을 마친 순위 대상 시도일 때만 채운다")
        LiteracyQuizMyRankResponse me,

        @Schema(description = "내 순위가 20위 밖일 때 앞뒤 2명과 나. 아니면 빈 배열")
        @NotNull
        List<LiteracyQuizRankerResponse> around
) {
}
