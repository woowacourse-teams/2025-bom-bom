package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeagueStandingTest {

    private static final LocalDateTime WEEK_START = LocalDateTime.of(2026, 12, 28, 0, 0);

    @Test
    void 승급_구역까지는_5위를_앞서는_데_필요한_XP다() {
        LeagueStanding standing = LeagueStanding.of(LeagueTier.GOLD, membersScoredByRank(20));

        assertSoftly(softly -> {
            softly.assertThat(standing.xpToPromotion(6L)).isEqualTo(11);
            softly.assertThat(standing.xpToPromotion(20L)).isEqualTo(151);
            softly.assertThat(standing.xpToPromotion(5L)).isZero();
        });
    }

    @Test
    void 다이아몬드는_승급까지_필요한_XP가_없다() {
        LeagueStanding standing = LeagueStanding.of(LeagueTier.DIAMOND, membersScoredByRank(20));

        assertThat(standing.xpToPromotion(6L)).isNull();
    }

    @Test
    void 하위_25퍼센트가_강등_구역이다() {
        LeagueStanding standing = LeagueStanding.of(LeagueTier.GOLD, membersScoredByRank(20));

        assertSoftly(softly -> {
            softly.assertThat(standing.isInDemotionZone(15L)).isFalse();
            softly.assertThat(standing.isInDemotionZone(16L)).isTrue();
        });
    }

    @ParameterizedTest
    @CsvSource({
            "115, 2, true",
            "116, 2, false",
            "115, 1, false",
            "115, 3, false"
    })
    void 이틀_읽은_강등_구역_회원은_오늘_하나로_벗어날_수_있을_때만_지킬_수_있다(
            int lastSafeScore,
            int readDays,
            boolean savable
    ) {
        LeagueMember lastRanked = memberScored(4L, 0);
        for (int day = 0; day < readDays; day++) {
            lastRanked.read(WEEK_START.plusDays(day), false);
        }
        LeagueStanding standing = LeagueStanding.of(LeagueTier.GOLD, List.of(
                memberScored(1L, 300),
                memberScored(2L, 200),
                memberScored(3L, lastSafeScore),
                lastRanked
        ));

        assertThat(standing.findSavableByReadingOn(DayOfWeek.SUNDAY).contains(lastRanked)).isEqualTo(savable);
    }

    @Test
    void 오늘_이미_읽은_회원은_지킬_대상이_아니다() {
        LeagueMember readToday = memberScored(2L, 0);
        readToday.read(WEEK_START, false);
        readToday.read(WEEK_START.plusDays(6), false);
        LeagueStanding standing = LeagueStanding.of(LeagueTier.GOLD, List.of(memberScored(1L, 100), readToday));

        assertThat(standing.findSavableByReadingOn(DayOfWeek.SUNDAY)).isEmpty();
    }

    @Test
    void 새싹은_강등이_없어_지킬_대상도_없다() {
        LeagueMember lastRanked = memberScored(2L, 0);
        lastRanked.read(WEEK_START, false);
        lastRanked.read(WEEK_START.plusDays(1), false);
        LeagueStanding standing = LeagueStanding.of(LeagueTier.SPROUT, List.of(memberScored(1L, 100), lastRanked));

        assertThat(standing.findSavableByReadingOn(DayOfWeek.SUNDAY)).isEmpty();
    }

    private static List<LeagueMember> membersScoredByRank(int memberCount) {
        return LongStream.rangeClosed(1, memberCount)
                .mapToObj(rank -> memberScored(rank, (int) (memberCount - rank) * 10))
                .toList();
    }

    private static LeagueMember memberScored(long memberId, int score) {
        return LeagueMember.builder()
                .id(memberId)
                .weekId(1L)
                .memberId(memberId)
                .groupId(1L)
                .score(score)
                .reachedAt(WEEK_START)
                .build();
    }
}
