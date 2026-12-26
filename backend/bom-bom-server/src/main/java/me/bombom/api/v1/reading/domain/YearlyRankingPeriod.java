package me.bombom.api.v1.reading.domain;

import java.time.LocalDate;
import java.time.Month;

/**
 * 연간 독서왕이 다루는 해. 새해 1월에는 올해 기록이 거의 없으므로 확정된 지난해 결과를 보여 준다.
 */
public record YearlyRankingPeriod(int year, LocalDate baseDate, boolean isClosed) {

    private static final int LAST_DAY_OF_DECEMBER = 31;

    public static YearlyRankingPeriod from(LocalDate today) {
        if (today.getMonth() == Month.JANUARY) {
            int lastYear = today.getYear() - 1;
            return new YearlyRankingPeriod(
                    lastYear,
                    LocalDate.of(lastYear, Month.DECEMBER, LAST_DAY_OF_DECEMBER),
                    true
            );
        }
        return new YearlyRankingPeriod(today.getYear(), today, false);
    }

    public LocalDate firstMonth() {
        return LocalDate.of(year, Month.JANUARY, 1);
    }

    public LocalDate lastMonth() {
        return LocalDate.of(year, Month.DECEMBER, 1);
    }
}
