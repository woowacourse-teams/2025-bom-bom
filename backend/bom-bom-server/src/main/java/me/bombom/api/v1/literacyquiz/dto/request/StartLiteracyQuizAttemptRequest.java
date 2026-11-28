package me.bombom.api.v1.literacyquiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizPlatform;

public record StartLiteracyQuizAttemptRequest(

        @Schema(description = "브라우저에 저장한 방문자 식별값(uuid)")
        @NotBlank
        @Size(max = 64)
        String visitorId,

        @Schema(description = "도전장을 보낸 사람의 시도 코드. 없는 코드면 무시한다.")
        String invitedByCode,

        @Schema(description = "유입 경로(utm_source 또는 인앱 브라우저 구분)")
        @Size(max = 50)
        String entrySource,

        @NotNull
        LiteracyQuizPlatform platform
) {
}
