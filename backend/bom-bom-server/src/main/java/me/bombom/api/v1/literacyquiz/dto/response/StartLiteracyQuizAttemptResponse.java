package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttempt;

public record StartLiteracyQuizAttemptResponse(

        @NotNull
        String attemptCode,

        @NotNull
        LocalDateTime startedAt,

        @Schema(description = "첫 시도면 true. 다시 풀기는 순위에서 빠진다.", requiredMode = RequiredMode.REQUIRED)
        boolean ranked
) {

    public static StartLiteracyQuizAttemptResponse from(LiteracyQuizAttempt attempt) {
        return new StartLiteracyQuizAttemptResponse(
                attempt.getAttemptCode(),
                attempt.getStartedAt(),
                attempt.isRanked()
        );
    }
}
