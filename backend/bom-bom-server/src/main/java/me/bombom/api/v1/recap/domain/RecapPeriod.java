package me.bombom.api.v1.recap.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

public record RecapPeriod(LocalDate start, LocalDate end, LocalDateTime now) {

    public RecapPeriod {
        if (start.isAfter(end) || end.isAfter(now.toLocalDate()) || end.isAfter(start.plusDays(365))) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE);
        }
    }

    public LocalDateTime endExclusive() {
        return end.equals(now.toLocalDate()) ? now.withNano(now.getNano() / 1000 * 1000).plusNanos(1000)
                : end.plusDays(1).atStartOfDay();
    }

    public boolean eligibleSince(LocalDateTime joinedAt) {
        return joinedAt != null && !joinedAt.toLocalDate().plusMonths(1).isAfter(end);
    }
}
