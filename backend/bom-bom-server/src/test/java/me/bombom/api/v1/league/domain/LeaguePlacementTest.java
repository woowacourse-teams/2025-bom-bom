package me.bombom.api.v1.league.domain;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LeaguePlacementTest {

    @Test
    void 다이아몬드부터_정해진_인원만큼_채우고_남으면_새싹이다() {
        Map<LeagueTier, Long> countsByTier = LeaguePlacement.place(400)
                .stream()
                .collect(groupingBy(identity(), counting()));

        assertThat(countsByTier).containsExactlyInAnyOrderEntriesOf(Map.of(
                LeagueTier.DIAMOND, 20L,
                LeagueTier.VIBRANIUM, 20L,
                LeagueTier.RUBY, 20L,
                LeagueTier.EMERALD, 40L,
                LeagueTier.PLATINUM, 60L,
                LeagueTier.GOLD, 80L,
                LeagueTier.SILVER, 100L,
                LeagueTier.SPROUT, 60L
        ));
    }

    @Test
    void 점수가_높은_순서대로_높은_단계에_들어간다() {
        List<LeagueTier> tiers = LeaguePlacement.place(41);

        assertThat(List.of(tiers.get(0), tiers.get(19), tiers.get(20), tiers.get(39), tiers.get(40))).containsExactly(
                LeagueTier.DIAMOND,
                LeagueTier.DIAMOND,
                LeagueTier.VIBRANIUM,
                LeagueTier.VIBRANIUM,
                LeagueTier.RUBY
        );
    }

    @Test
    void 회원이_없으면_배치하지_않는다() {
        assertThat(LeaguePlacement.place(0)).isEmpty();
    }
}
