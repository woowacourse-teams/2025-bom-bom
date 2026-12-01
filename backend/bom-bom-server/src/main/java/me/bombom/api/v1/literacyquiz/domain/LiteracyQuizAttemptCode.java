package me.bombom.api.v1.literacyquiz.domain;

import java.security.SecureRandom;

/**
 * 도전장 링크에 들어가는 시도 코드. 헷갈리는 0, O, 1, I를 뺀 대문자와 숫자 8자다.
 */
public final class LiteracyQuizAttemptCode {

    public static final int LENGTH = 8;

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private LiteracyQuizAttemptCode() {
    }

    public static String generate() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int index = 0; index < LENGTH; index++) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    public static boolean hasValidLength(String code) {
        return code != null && code.length() == LENGTH;
    }
}
