package me.bombom.api.v1.league.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NonNull;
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
    // 웹이 아직 옛 이름으로 주고받아 응답에는 옛 이름을 쓴다.
    @JsonProperty(LeagueTier.LEGACY_AURORA_NAME)
    AURORA("오로라"),
    DIAMOND("다이아몬드"),
    ;

    /**
     * 오로라의 옛 이름. 이름을 바꾸는 동안 DB와 요청에 두 이름이 섞여 있어 모두 오로라로 읽는다.
     */
    static final String LEGACY_AURORA_NAME = "VIBRANIUM";

    private final String displayName;

    /**
     * 리그에 참여하지 않은 회원은 단계가 없다.
     */
    public static LeagueTier ofNullable(String name) {
        return name == null ? null : from(name);
    }

    public static LeagueTier from(@NonNull String name) {
        return LEGACY_AURORA_NAME.equals(name) ? AURORA : valueOf(name);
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
