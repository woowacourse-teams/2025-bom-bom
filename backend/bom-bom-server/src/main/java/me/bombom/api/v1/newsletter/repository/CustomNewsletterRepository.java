package me.bombom.api.v1.newsletter.repository;

import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.common.CountryCode;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.newsletter.dto.NewsletterResponse;

public interface CustomNewsletterRepository {

    default List<NewsletterResponse> findNewslettersInfo(
            Long memberId,
            boolean includeSuspended,
            LocalDate suspendedHiddenThresholdDate
    ) {
        return findNewslettersInfo(memberId, includeSuspended, suspendedHiddenThresholdDate, Language.KO, null);
    }

    List<NewsletterResponse> findNewslettersInfo(
            Long memberId,
            boolean includeSuspended,
            LocalDate suspendedHiddenThresholdDate,
            Language language,
            CountryCode publicationCountry
    );
}
