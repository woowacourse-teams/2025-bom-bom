package me.bombom.api.v1.literacyquiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClaimLiteracyQuizAttemptsRequest(

        @NotBlank
        @Size(max = 64)
        String visitorId
) {
}
