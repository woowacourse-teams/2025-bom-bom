package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LiteracyQuizSubmissionResponse(

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int correctCount,

        @Schema(description = "서버가 계산한 걸린 시간(최대 3600초)", requiredMode = RequiredMode.REQUIRED)
        int elapsedSeconds,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        boolean ranked,

        @Schema(description = "닉네임을 등록하면 받을 순위. ranked가 false면 null")
        Integer expectedRank,

        @Schema(description = "제출을 마친 순위 대상 시도 수", requiredMode = RequiredMode.REQUIRED)
        long participantCount,

        @NotNull
        List<LiteracyQuizQuestionResultResponse> questions
) {
}
