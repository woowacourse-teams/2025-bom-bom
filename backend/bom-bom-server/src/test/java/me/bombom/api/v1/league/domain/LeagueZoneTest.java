package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeagueZoneTest {

    @ParameterizedTest
    @CsvSource({
            "GOLD, 20, 5, 5",
            "GOLD, 19, 4, 4",
            "GOLD, 11, 2, 2",
            "GOLD, 3, 1, 1",
            "GOLD, 2, 1, 1",
            "GOLD, 1, 1, 0",
            "SPROUT, 20, 5, 0",
            "DIAMOND, 20, 0, 5",
            "DIAMOND, 2, 0, 1",
            "DIAMOND, 1, 0, 0"
    })
    void 단계와_인원에_따라_승급과_강등_인원이_정해진다(
            LeagueTier tier,
            int memberCount,
            int promotionCount,
            int demotionCount
    ) {
        assertThat(LeagueZone.of(tier, memberCount))
                .isEqualTo(new LeagueZone(memberCount, promotionCount, demotionCount));
    }

    @ParameterizedTest
    @CsvSource({
            "1, PROMOTED",
            "5, PROMOTED",
            "6, STAYED",
            "15, STAYED",
            "16, DEMOTED",
            "20, DEMOTED"
    })
    void 스무_명_조는_5위까지_올라가고_16위부터_내려간다(int rank, LeagueResult expected) {
        LeagueZone zone = LeagueZone.of(LeagueTier.GOLD, 20);

        assertThat(zone.judge(rank, true)).isEqualTo(expected);
    }

    @Test
    void 하나도_읽지_않으면_승급_구역이어도_그대로다() {
        LeagueZone zone = LeagueZone.of(LeagueTier.GOLD, 20);

        assertSoftly(softly -> {
            softly.assertThat(zone.judge(5, false)).isEqualTo(LeagueResult.STAYED);
            softly.assertThat(zone.judge(16, false)).isEqualTo(LeagueResult.DEMOTED);
        });
    }

    @Test
    void 결과에_따라_한_단계씩_움직인다() {
        assertSoftly(softly -> {
            softly.assertThat(LeagueResult.PROMOTED.nextTier(LeagueTier.GOLD)).isEqualTo(LeagueTier.PLATINUM);
            softly.assertThat(LeagueResult.STAYED.nextTier(LeagueTier.GOLD)).isEqualTo(LeagueTier.GOLD);
            softly.assertThat(LeagueResult.DEMOTED.nextTier(LeagueTier.GOLD)).isEqualTo(LeagueTier.SILVER);
            softly.assertThat(LeagueResult.PROMOTED.nextTier(LeagueTier.DIAMOND)).isEqualTo(LeagueTier.DIAMOND);
            softly.assertThat(LeagueResult.DEMOTED.nextTier(LeagueTier.SPROUT)).isEqualTo(LeagueTier.SPROUT);
        });
    }
}
