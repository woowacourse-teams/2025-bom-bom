package me.bombom.api.v1.member.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import me.bombom.api.v1.member.enums.Gender;
import me.bombom.api.v1.member.enums.Language;
import me.bombom.api.v1.member.util.UserInfoValidator;
import org.hibernate.validator.constraints.Length;

public record MemberSignupRequest(

        @NotNull
        @Pattern(regexp = UserInfoValidator.NICKNAME_REGEX_PATTERN)
        @Length(min = UserInfoValidator.NICKNAME_MIN_LENGTH, max = UserInfoValidator.NICKNAME_MAX_LENGTH)
        String nickname,

        @NotNull
        @Pattern(regexp = UserInfoValidator.EMAIL_REGEX_PATTERN)
        @Length(min = UserInfoValidator.EMAIL_MIN_LENGTH, max = UserInfoValidator.EMAIL_MAX_LENGTH)
        String email,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate birthDate,

        Gender gender,

        @Schema(description = "서비스 언어. 대소문자를 구분하지 않으며, 보내지 않으면 ko로 가입한다.", allowableValues = {"ko", "en"})
        Language preferredLocale,

        @Schema(description = "비회원으로 문해력 평가를 푼 브라우저의 방문자 식별값. 없으면 보내지 않는다.")
        @Size(max = 64)
        String literacyVisitorId
) {
        public MemberSignupRequest {
                if (gender == null) {
                        gender = Gender.NONE;
                }
                if (preferredLocale == null) {
                        preferredLocale = Language.KO;
                }
        }
}
