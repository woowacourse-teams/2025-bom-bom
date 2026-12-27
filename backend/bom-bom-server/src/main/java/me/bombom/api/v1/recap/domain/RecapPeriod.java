package me.bombom.api.v1.recap.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import org.springframework.util.MultiValueMap;

public record RecapPeriod(LocalDate start, LocalDate end, LocalDateTime now) {

    public RecapPeriod {
        if (start.isAfter(end) || end.isAfter(now.toLocalDate()) || end.isAfter(start.plusDays(365))) {
            throw invalid();
        }
    }

    public static RecapPeriod from(MultiValueMap<String, String> params, LocalDateTime now) {
        return new RecapPeriod(parse(params.get("startDate")), parse(params.get("endDate")), now);
    }

    private static LocalDate parse(List<String> values) {
        if (values == null || values.size() != 1 || !values.getFirst().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw invalid();
        }
        try {
            return LocalDate.parse(values.getFirst());
        } catch (DateTimeParseException e) {
            throw invalid();
        }
    }

    private static CIllegalArgumentException invalid() {
        return new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE);
    }

    public LocalDateTime endExclusive() {
        return end.equals(now.toLocalDate()) ? now.withNano(now.getNano() / 1000 * 1000).plusNanos(1000)
                : end.plusDays(1).atStartOfDay();
    }

    public boolean eligibleSince(LocalDateTime joinedAt) {
        return joinedAt != null && !joinedAt.toLocalDate().plusMonths(1).isAfter(end);
    }
}
