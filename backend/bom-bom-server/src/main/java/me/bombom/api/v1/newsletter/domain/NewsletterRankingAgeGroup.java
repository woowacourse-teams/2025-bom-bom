package me.bombom.api.v1.newsletter.domain;

import java.util.List;
import me.bombom.api.v1.subscribe.domain.AgeGroup;

public enum NewsletterRankingAgeGroup {

    ALL,
    AGE10S,
    AGE20S,
    AGE30S,
    AGE40S,
    AGE50PLUS;

    public static final int UNKNOWN_BIRTH_YEAR = 0;

    /**
     * 회원 한 명이 세어지는 순위들. 모든 회원은 전체에 들어가고, 생년월일을 등록했으면 연령대에도 들어간다.
     */
    public static List<NewsletterRankingAgeGroup> of(int birthYear, int currentYear) {
        if (birthYear == UNKNOWN_BIRTH_YEAR) {
            return List.of(ALL);
        }
        return switch (AgeGroup.fromBirthYear(currentYear, birthYear)) {
            case AGE0S -> List.of(ALL);
            case AGE10S -> List.of(ALL, AGE10S);
            case AGE20S -> List.of(ALL, AGE20S);
            case AGE30S -> List.of(ALL, AGE30S);
            case AGE40S -> List.of(ALL, AGE40S);
            case AGE50S, AGE60PLUS -> List.of(ALL, AGE50PLUS);
        };
    }

    public boolean isAll() {
        return this == ALL;
    }
}
