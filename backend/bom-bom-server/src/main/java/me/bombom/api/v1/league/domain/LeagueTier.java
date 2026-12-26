package me.bombom.api.v1.league.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 리그 단계. 아래에서 위로 선언하며, 승급과 강등은 이 순서를 한 칸씩 움직인다.
 */
@Getter
@RequiredArgsConstructor
public enum LeagueTier {

    SPROUT("새싹"),
    SILVER("실버"),
    GOLD("골드"),
    PLATINUM("플래티넘"),
    EMERALD("에메랄드"),
    RUBY("루비"),
    VIBRANIUM("비브라늄"),
    DIAMOND("다이아몬드"),
    ;

    private final String displayName;

    /**
     * 리그에 참여하지 않은 회원은 단계가 없다.
     */
    public static LeagueTier ofNullable(String name) {
        return name == null ? null : valueOf(name);
    }

    public boolean isLowest() {
        return this == SPROUT;
    }

    public boolean isHighest() {
        return this == DIAMOND;
    }

    public LeagueTier higher() {
        return isHighest() ? this : values()[ordinal() + 1];
    }

    public LeagueTier lower() {
        return isLowest() ? this : values()[ordinal() - 1];
    }
}
