package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeagueWeekTest {

    private static final LocalDateTime OPENED_AT = LocalDateTime.of(2026, 12, 28, 0, 0, 20);

    @ParameterizedTest
    @CsvSource({
            "2026-12-27, 2026-12-21",
            "2026-12-28, 2026-12-28",
            "2027-01-03, 2026-12-28",
            "2027-01-04, 2027-01-04"
    })
    void 한_주는_월요일에_시작한다(LocalDate date, LocalDate expectedStartDate) {
        assertThat(LeagueWeek.startDateOf(date)).isEqualTo(expectedStartDate);
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-28, 6",
            "2026-12-31, 3",
            "2027-01-03, 0",
            "2027-01-04, 0"
    })
    void 남은_날은_오늘을_빼고_일요일까지_센다(LocalDate today, int expectedDaysLeft) {
        assertThat(LeagueWeek.open(OPENED_AT).countDaysLeft(today)).isEqualTo(expectedDaysLeft);
    }

    @Test
    void 편성하기_전이나_마감한_뒤의_읽기는_받지_않는다() {
        LeagueWeek week = LeagueWeek.open(OPENED_AT);
        boolean acceptsBeforeOpen = week.accepts(OPENED_AT.minusSeconds(1));
        boolean acceptsAfterOpen = week.accepts(OPENED_AT);

        week.settle(LocalDateTime.of(2027, 1, 4, 0, 0, 20));

        assertSoftly(softly -> {
            softly.assertThat(acceptsBeforeOpen).isFalse();
            softly.assertThat(acceptsAfterOpen).isTrue();
            softly.assertThat(week.accepts(OPENED_AT.plusDays(1))).isFalse();
        });
    }
}
