package me.bombom.api.v1.reading.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class YearlyRankingPeriodTest {

    @ParameterizedTest
    @CsvSource({
            "2026-12-31, 2026, 2026-12-31, false",
            "2027-01-01, 2026, 2026-12-31, true",
            "2027-01-31, 2026, 2026-12-31, true",
            "2027-02-01, 2027, 2027-02-01, false"
    })
    void 새해_1월에는_확정된_지난해를_보여_준다(LocalDate today, int year, LocalDate baseDate, boolean closed) {
        assertThat(YearlyRankingPeriod.from(today)).isEqualTo(new YearlyRankingPeriod(year, baseDate, closed));
    }
}
