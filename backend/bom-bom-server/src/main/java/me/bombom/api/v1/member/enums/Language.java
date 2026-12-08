package me.bombom.api.v1.member.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

/**
 * 회원이 사용하는 서비스 언어. 가입할 때 받고, 보내지 않으면 한국어로 둔다.
 * API에서는 ISO 639-1 소문자 코드(ko, en)로 주고받고, 요청은 대소문자를 구분하지 않는다. DB에는 enum 이름(KO, EN)으로 저장한다.
 */
public enum Language {

    KO("ko"),
    EN("en"),
    ;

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
        return Arrays.stream(values())
                .filter(language -> language.code.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("지원하지 않는 언어입니다: " + value));
    }
}
