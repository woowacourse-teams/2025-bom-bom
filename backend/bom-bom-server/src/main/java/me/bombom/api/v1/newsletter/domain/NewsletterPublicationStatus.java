package me.bombom.api.v1.newsletter.domain;

import java.time.Clock;
import java.time.LocalDate;

public enum NewsletterPublicationStatus {

    ACTIVE,        // 발행중
    SUSPENDED,     // 휴재
    DISCONTINUED;  // 폐간

    private static final int SUSPENDED_HIDDEN_AFTER_MONTHS = 6;

    public static LocalDate suspendedVisibilityCutoff(Clock clock) {
        return LocalDate.now(clock).minusMonths(SUSPENDED_HIDDEN_AFTER_MONTHS);
    }
}
