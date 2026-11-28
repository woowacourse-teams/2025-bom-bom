package me.bombom.api.v1.literacyquiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RegisterLiteracyQuizNicknameRequest(

        @Schema(description = "랭킹에 보일 닉네임(2~10자)")
        @NotNull
        String nickname
) {
}
