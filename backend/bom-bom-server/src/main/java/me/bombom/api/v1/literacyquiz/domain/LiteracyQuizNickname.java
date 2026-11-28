package me.bombom.api.v1.literacyquiz.domain;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

/**
 * 랭킹에 보이는 닉네임 규칙. 회원 닉네임과 달리 로그인 없이 쓰므로 길이와 금칙어만 본다.
 */
public final class LiteracyQuizNickname {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 10;

    private static final List<String> FORBIDDEN_WORDS = List.of(
            "시발", "씨발", "병신", "개새", "좆", "http", "www.",
            "봄봄", "운영자", "관리자"
    );
    // 제어 문자(Cc)와 zero-width 같은 보이지 않는 형식 문자(Cf)는 금칙어를 쪼개는 데 쓰이므로 받지 않는다.
    private static final Pattern INVISIBLE_CHARACTERS = Pattern.compile("[\\p{Cc}\\p{Cf}]");
    // 전각 공백·줄 없는 공백 등 모든 공백 구분 문자를 빼고 금칙어를 찾는다.
    private static final Pattern SEPARATORS = Pattern.compile("[\\p{Z}\\s]");

    private LiteracyQuizNickname() {
    }

    /**
     * 앞뒤 공백을 뺀 닉네임을 돌려준다. 규칙에 맞지 않으면 400 예외를 던진다.
     */
    public static String normalize(String nickname) {
        String stripped = nickname == null ? "" : nickname.strip();
        if (INVISIBLE_CHARACTERS.matcher(stripped).find()) {
            throw invalid("invisible_character");
        }
        String compact = SEPARATORS.matcher(stripped).replaceAll("").toLowerCase(Locale.ROOT);
        if (compact.isEmpty()) {
            throw invalid("blank");
        }
        int length = stripped.codePointCount(0, stripped.length());
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw invalid("length").addContext("length", length);
        }
        if (FORBIDDEN_WORDS.stream().anyMatch(compact::contains)) {
            throw invalid("forbidden_word");
        }
        return stripped;
    }

    private static CIllegalArgumentException invalid(String reason) {
        return new CIllegalArgumentException(ErrorDetail.INVALID_LITERACY_QUIZ_NICKNAME)
                .addContext("reason", reason);
    }
}
