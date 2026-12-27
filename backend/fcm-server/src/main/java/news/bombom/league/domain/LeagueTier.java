package news.bombom.league.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 리그 단계와 푸시에 쓰는 이름. VIBRANIUM은 저장된 값만 그대로 두고 회원에게는 오로라로 보여 준다.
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
    VIBRANIUM("오로라를"),
    DIAMOND("다이아몬드를"),
    ;

    private final String nameWithObjectParticle;
}
