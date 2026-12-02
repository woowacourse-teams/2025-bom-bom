package me.bombom.api.v1.reading.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;

/**
 * 최근 연속 읽기 기록을 조회하는 기간. 오늘(endDate)을 포함한 최근 N일이다.
 */
public record StreakPeriod(LocalDate startDate, LocalDate endDate) {

    public static final int MIN_DAYS = 1;
    public static final int MAX_DAYS = 31;

    public StreakPeriod {
        Objects.requireNonNull(startDate, "startDate는 null일 수 없습니다.");
        Objects.requireNonNull(endDate, "endDate는 null일 수 없습니다.");
        if (startDate.isAfter(endDate)) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                    .addContext(ErrorContextKeys.DETAIL, "startDate는 endDate보다 늦을 수 없습니다.")
                    .addContext("startDate", startDate)
                    .addContext("endDate", endDate);
        }
    }

    public static StreakPeriod recent(LocalDate today, int days) {
        if (days < MIN_DAYS || days > MAX_DAYS) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                    .addContext(ErrorContextKeys.DETAIL, "days는 허용 범위를 벗어날 수 없습니다.")
                    .addContext("days", days)
                    .addContext("allowedRange", MIN_DAYS + "~" + MAX_DAYS);
        }
        return new StreakPeriod(today.minusDays(days - 1L), today);
    }

    public List<LocalDate> dates() {
        return startDate.datesUntil(endDate.plusDays(1)).toList();
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public LocalDateTime startInclusive() {
        return startDate.atStartOfDay();
    }

    public LocalDateTime endExclusive() {
        return endDate.plusDays(1).atStartOfDay();
    }
}
