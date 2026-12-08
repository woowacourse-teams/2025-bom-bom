package me.bombom.api.v1.member.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.enums.Language;

@Builder
public record MemberProfileResponse(

        @NotNull
        Long id,

        @NotNull
        String email,

        @NotNull
        String nickname,

        String profileImageUrl,

        @Schema(description = "회원에게 저장된 서비스 언어", allowableValues = {"ko", "en"})
        @NotNull
        Language preferredLocale
) {

    public static MemberProfileResponse from(Member member) {
        return MemberProfileResponse.builder()
                .id(member.getId())
                .email(member.getEmail())
                .nickname(member.getNickname())
                .profileImageUrl(member.getProfileImageUrl())
                .preferredLocale(member.getPreferredLocale())
                .build();
    }
}
