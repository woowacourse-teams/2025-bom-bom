package me.bombom.api.v1.literacyquiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LiteracyQuizQuestionResultResponse(

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int number,

        @Schema(description = "맞혔는지", requiredMode = RequiredMode.REQUIRED)
        boolean correct,

        @Schema(description = "정답 번호")
        @NotNull
        List<Integer> answer,

        @Schema(description = "해설(일반 텍스트)")
        @NotNull
        String explanation
) {
}
