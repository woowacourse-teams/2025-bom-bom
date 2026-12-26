package news.bombom.league.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LeagueTier {

    SPROUT("새싹을"),
    SILVER("실버를"),
    GOLD("골드를"),
    PLATINUM("플래티넘을"),
    EMERALD("에메랄드를"),
    RUBY("루비를"),
    VIBRANIUM("비브라늄을"),
    DIAMOND("다이아몬드를"),
    ;

    private final String nameWithObjectParticle;
}
