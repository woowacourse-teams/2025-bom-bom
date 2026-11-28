package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttempt;

/**
 * 닉네임과 기록. 시작 화면의 1등과 도전장 조회에 쓴다.
 */
public record LiteracyQuizRecordResponse(

        String nickname,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int correctCount,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int elapsedSeconds
) {

    public static LiteracyQuizRecordResponse from(LiteracyQuizAttempt attempt) {
        return new LiteracyQuizRecordResponse(
                attempt.getNickname(),
                attempt.getCorrectCount(),
                attempt.getElapsedSeconds()
        );
    }
}
