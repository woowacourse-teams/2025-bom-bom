package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LeagueMemberTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 28);
    private static final LocalDateTime WEEK_START = MONDAY.atStartOfDay();

    @ParameterizedTest
    @MethodSource("weeklyReadings")
    void 읽은_요일과_개수에_따라_정해진_XP를_받는다(List<Integer> dailyReadCounts, int expectedScore) {
        LeagueMember leagueMember = createLeagueMember(1L, 0);

        readOnArrivalDay(leagueMember, dailyReadCounts);

        assertThat(leagueMember.getScore()).isEqualTo(expectedScore);
    }

    static Stream<Arguments> weeklyReadings() {
        return Stream.of(
                Arguments.of(List.of(7, 0, 0, 0, 0, 0, 0), 58),
                Arguments.of(List.of(1, 1, 1, 1, 1, 1, 1), 346),
                Arguments.of(List.of(1, 1, 1, 1, 1, 0, 0), 290),
                Arguments.of(List.of(1, 0, 1, 0, 1, 0, 0), 134),
                Arguments.of(List.of(0, 2, 0, 2, 0, 0, 2), 179),
                Arguments.of(List.of(1, 1, 1, 1, 0, 1, 1), 318),
                Arguments.of(List.of(3, 3, 3, 3, 3, 0, 0), 440),
                Arguments.of(List.of(3, 3, 3, 3, 3, 3, 3), 556)
        );
    }

    @Test
    void 읽지_않고_매일_접속만_하면_접속_XP만_받는다() {
        LeagueMember leagueMember = createLeagueMember(1L, 0);

        for (int day = 0; day < 7; day++) {
            leagueMember.visit(WEEK_START.plusDays(day).plusHours(9));
            leagueMember.visit(WEEK_START.plusDays(day).plusHours(21));
        }

        assertSoftly(softly -> {
            softly.assertThat(leagueMember.getScore()).isEqualTo(21);
            softly.assertThat(leagueMember.hasRead()).isFalse();
            softly.assertThat(leagueMember.getReadDays()).isEmpty();
        });
    }

    @Test
    void 도착한_날이_지난_글은_도착한_날_보너스를_받지_않는다() {
        LeagueMember leagueMember = createLeagueMember(1L, 0);

        leagueMember.read(WEEK_START.plusHours(9), false);

        assertThat(leagueMember.getScore()).isEqualTo(3 + 10 + 10);
    }

    @Test
    void 꾸준함_최대_보너스로_시작해_매일_3개씩_읽으면_606_XP다() {
        LeagueMember leagueMember = createLeagueMember(1L, LeagueXp.ofKeepWeeks(12));

        readOnArrivalDay(leagueMember, List.of(3, 3, 3, 3, 3, 3, 3));

        assertThat(leagueMember.getScore()).isEqualTo(606);
    }

    @Test
    void 하루_3개를_넘게_읽어도_읽은_수는_모두_센다() {
        LeagueMember leagueMember = createLeagueMember(1L, 0);

        readOnArrivalDay(leagueMember, List.of(12, 0, 0, 0, 0, 0, 0));

        assertSoftly(softly -> {
            softly.assertThat(leagueMember.getScore()).isEqualTo(58);
            softly.assertThat(leagueMember.getReadCount()).isEqualTo(12);
            softly.assertThat(leagueMember.getDailyReadCounts()).isEqualTo("9000000");
        });
    }

    @Test
    void 어제_읽기가_오늘_읽기보다_늦게_처리돼도_XP가_같다() {
        LeagueMember inOrder = createLeagueMember(1L, 0);
        LeagueMember reversed = createLeagueMember(2L, 0);
        LocalDateTime mondayNight = WEEK_START.plusHours(23).plusMinutes(59);
        LocalDateTime tuesdayMidnight = WEEK_START.plusDays(1);

        inOrder.read(mondayNight, true);
        inOrder.read(tuesdayMidnight, true);
        reversed.read(tuesdayMidnight, true);
        reversed.read(mondayNight, true);

        assertSoftly(softly -> {
            softly.assertThat(reversed.getScore()).isEqualTo(inOrder.getScore());
            softly.assertThat(reversed.getReachedAt()).isEqualTo(inOrder.getReachedAt());
            softly.assertThat(reversed.getReadDays()).containsExactly(DayOfWeek.MONDAY, DayOfWeek.TUESDAY);
        });
    }

    @Test
    void 순위는_XP_읽은_날_먼저_도달한_순으로_정한다() {
        LeagueMember highScore = createLeagueMember(1L, 100);
        LeagueMember twoReadDays = createLeagueMember(2L, 0);
        twoReadDays.read(WEEK_START.plusHours(1), false);
        twoReadDays.read(WEEK_START.plusDays(1).plusHours(1), false);
        LeagueMember lateOneReadDay = createLeagueMember(3L, 23);
        lateOneReadDay.read(WEEK_START.plusDays(1).plusHours(3), false);
        LeagueMember earlyOneReadDay = createLeagueMember(4L, 23);
        earlyOneReadDay.read(WEEK_START.plusDays(1).plusHours(2), false);

        List<LeagueMember> ranked = Stream.of(lateOneReadDay, earlyOneReadDay, twoReadDays, highScore)
                .sorted(LeagueMember.RANK_ORDER)
                .toList();

        assertThat(ranked).containsExactly(highScore, twoReadDays, earlyOneReadDay, lateOneReadDay);
    }

    private static void readOnArrivalDay(LeagueMember leagueMember, List<Integer> dailyReadCounts) {
        for (int day = 0; day < dailyReadCounts.size(); day++) {
            for (int order = 0; order < dailyReadCounts.get(day); order++) {
                leagueMember.read(WEEK_START.plusDays(day).plusHours(8).plusMinutes(order), true);
            }
        }
    }

    private static LeagueMember createLeagueMember(Long memberId, int startScore) {
        return LeagueMember.builder()
                .id(memberId)
                .weekId(1L)
                .memberId(memberId)
                .groupId(1L)
                .score(startScore)
                .reachedAt(WEEK_START)
                .build();
    }
}
