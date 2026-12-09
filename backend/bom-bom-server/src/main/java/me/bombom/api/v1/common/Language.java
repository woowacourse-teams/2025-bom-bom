package me.bombom.api.v1.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

/** 봄봄에서 지원하는 언어를 ISO 639-1 코드로 표현한다. */
public enum Language {

    KO("ko"),
    EN("en");

    private final String code;

    Language(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }

    @JsonCreator
    public static Language from(String value) {
        return findByCode(value == null ? null : value.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE));
    }

    public static Language fromQuery(String code) {
        return findByCode(code)
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.INVALID_REQUEST_PARAMETER_VALIDATION)
                        .addContext("language", code)
                        .addContext("supportedLanguages", String.join(", ", Arrays.stream(values()).map(Language::code).toList())));
    }

    private static Optional<Language> findByCode(String code) {
        return Arrays.stream(values())
                .filter(language -> language.code.equals(code))
                .findFirst();
    }
}
