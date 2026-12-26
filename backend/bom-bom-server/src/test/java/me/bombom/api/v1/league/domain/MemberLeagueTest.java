package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MemberLeagueTest {

    private static final LocalDateTime WEEK_START = LocalDateTime.of(2026, 12, 28, 0, 0);

    @Test
    void 주_3일을_읽으면_꾸준함이_이어지고_결과대로_단계가_바뀐다() {
        MemberLeague memberLeague = createMemberLeague(LeagueTier.GOLD, 1, 2);

        memberLeague.closeWeek(closedLeagueMember(3, LeagueResult.PROMOTED));

        assertSoftly(softly -> {
            softly.assertThat(memberLeague.getTier()).isEqualTo(LeagueTier.PLATINUM);
            softly.assertThat(memberLeague.getKeepWeeks()).isEqualTo(3);
            softly.assertThat(memberLeague.getKeepBonus()).isEqualTo(30);
            softly.assertThat(memberLeague.getIdleWeeks()).isZero();
        });
    }

    @Test
    void 주_2일만_읽으면_꾸준함이_0으로_돌아간다() {
        MemberLeague memberLeague = createMemberLeague(LeagueTier.GOLD, 0, 7);

        memberLeague.closeWeek(closedLeagueMember(2, LeagueResult.STAYED));

        assertSoftly(softly -> {
            softly.assertThat(memberLeague.getKeepWeeks()).isZero();
            softly.assertThat(memberLeague.getKeepBonus()).isZero();
        });
    }

    @Test
    void 두_주_연속_하나도_읽지_않으면_리그에서_빠진다() {
        MemberLeague memberLeague = createMemberLeague(LeagueTier.GOLD, 0, 0);

        memberLeague.closeWeek(closedLeagueMember(0, LeagueResult.DEMOTED));
        boolean droppedAfterFirstWeek = memberLeague.isDropped();
        memberLeague.closeWeek(closedLeagueMember(0, LeagueResult.DEMOTED));

        assertSoftly(softly -> {
            softly.assertThat(droppedAfterFirstWeek).isFalse();
            softly.assertThat(memberLeague.isDropped()).isTrue();
        });
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 10", "4, 40", "5, 50", "6, 50", "30, 50"})
    void 꾸준함_보너스는_주마다_10씩_늘고_50에서_멈춘다(int keepWeeks, int expectedBonus) {
        assertThat(createMemberLeague(LeagueTier.GOLD, 0, keepWeeks).getKeepBonus()).isEqualTo(expectedBonus);
    }

    private static MemberLeague createMemberLeague(
            LeagueTier tier,
            int idleWeeks,
            int keepWeeks
    ) {
        return MemberLeague.builder()
                .memberId(1L)
                .tier(tier)
                .idleWeeks(idleWeeks)
                .keepWeeks(keepWeeks)
                .build();
    }

    private static LeagueMember closedLeagueMember(int readDays, LeagueResult result) {
        LeagueMember leagueMember = LeagueMember.builder()
                .weekId(1L)
                .memberId(1L)
                .groupId(1L)
                .reachedAt(WEEK_START)
                .build();
        for (int day = 0; day < readDays; day++) {
            leagueMember.read(WEEK_START.plusDays(day).plusHours(9), true);
        }
        leagueMember.close(1, result);
        return leagueMember;
    }
}
