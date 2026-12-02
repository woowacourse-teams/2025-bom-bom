package me.bombom.api.v1.literacyquiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterLiteracyQuizNicknameRequest(

        @Schema(description = "시도를 시작할 때 보낸 방문자 식별값. 다르면 404")
        @NotBlank
        @Size(max = 64)
        String visitorId,

        @Schema(description = "랭킹에 보일 닉네임(2~10자)")
        @NotNull
        String nickname
) {
}
