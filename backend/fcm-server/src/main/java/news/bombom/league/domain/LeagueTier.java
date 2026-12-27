package news.bombom.league.domain;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * 리그 단계와 푸시에 쓰는 이름.
 */
@Getter
@RequiredArgsConstructor
public enum LeagueTier {

    SPROUT("새싹을"),
    SILVER("실버를"),
    GOLD("골드를"),
    PLATINUM("플래티넘을"),
    EMERALD("에메랄드를"),
    RUBY("루비를"),
    AURORA("오로라를"),
    DIAMOND("다이아몬드를"),
    ;

    /**
     * 오로라의 옛 이름. API 서버가 저장하는 값을 바꾸는 동안 두 이름이 섞여 있어 모두 오로라로 읽는다.
     */
    private static final String LEGACY_AURORA_NAME = "VIBRANIUM";

    private final String nameWithObjectParticle;

    public static LeagueTier from(@NonNull String name) {
        return LEGACY_AURORA_NAME.equals(name) ? AURORA : valueOf(name);
    }
}
