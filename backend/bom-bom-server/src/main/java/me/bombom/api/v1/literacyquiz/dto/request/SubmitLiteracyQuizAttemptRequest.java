package me.bombom.api.v1.literacyquiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SubmitLiteracyQuizAttemptRequest(

        @Schema(description = "시도를 시작할 때 보낸 방문자 식별값. 다르면 404")
        @NotBlank
        @Size(max = 64)
        String visitorId,

        @Schema(description = "문항 순서대로 고른 번호. 빈 배열은 풀지 않은 문항", example = "[[1],[1,3],[3],[2],[4]]")
        @NotNull
        @Size(min = 5, max = 5)
        List<List<Integer>> answers
) {
}
