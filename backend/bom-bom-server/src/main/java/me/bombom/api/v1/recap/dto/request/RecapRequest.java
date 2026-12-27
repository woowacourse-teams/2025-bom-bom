package me.bombom.api.v1.recap.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.recap.domain.RecapPeriod;

public record RecapRequest(String startDate, String endDate) {

    public RecapPeriod toPeriod(LocalDateTime now) {
        return new RecapPeriod(parse(startDate), parse(endDate), now);
    }

    private static LocalDate parse(String value) {
        if (value == null || !value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE);
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE);
        }
    }
}
