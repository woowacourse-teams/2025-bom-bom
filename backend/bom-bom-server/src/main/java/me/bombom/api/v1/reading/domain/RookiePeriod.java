package me.bombom.api.v1.reading.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 가입한 날을 1일째로 세어 100일째까지 루키로 본다.
 */
public record RookiePeriod(LocalDate today) {

    private static final int ROOKIE_DAYS = 100;

    public LocalDateTime joinedFrom() {
        return today.minusDays(ROOKIE_DAYS - 1).atStartOfDay();
    }
}
