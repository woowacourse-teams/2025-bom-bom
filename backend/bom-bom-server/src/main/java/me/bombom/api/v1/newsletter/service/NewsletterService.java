package me.bombom.api.v1.newsletter.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.CountryCode;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.newsletter.domain.Newsletter;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.dto.CategoryNameResponse;
import me.bombom.api.v1.newsletter.dto.CategoryResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterWithDetailResponse;
import me.bombom.api.v1.newsletter.dto.NewslettersResponse;
import me.bombom.api.v1.newsletter.repository.CategoryRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NewsletterService {

    private final NewsletterRepository newsletterRepository;
    private final CategoryRepository categoryRepository;
    private final Clock clock;

    public List<CategoryNameResponse> getCategoryNames(Language language) {
        return categoryRepository.findCategoryNames(language.code());
    }

    public NewslettersResponse getNewsletters(
            Long memberId,
            boolean includeSuspended,
            Long categoryId,
            Language language,
            CountryCode publicationCountry
    ) {
        LocalDate suspendedHiddenThresholdDate = NewsletterPublicationStatus.suspendedVisibilityCutoff(clock);
        List<NewsletterResponse> allNewsletters = newsletterRepository.findNewslettersInfo(
                memberId,
                includeSuspended,
                suspendedHiddenThresholdDate,
                language,
                publicationCountry
        );

        List<CategoryResponse> categories = CategoryResponse.from(allNewsletters);
        List<NewsletterResponse> newsletters = (categoryId == null)
                ? allNewsletters : getCategoryFilteredNewsletters(categoryId, allNewsletters);

        return NewslettersResponse.of(categories, newsletters);
    }

    public NewsletterWithDetailResponse getNewsletterWithDetail(Long newsletterId, Long memberId, Language language) {
        return newsletterRepository.findNewsletterWithDetailById(newsletterId, memberId, language == Language.KO ? null : language.code())
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext(ErrorContextKeys.ENTITY_TYPE, "newsletter")
                        .addContext(ErrorContextKeys.NEWSLETTER_ID, newsletterId));
    }

    public Newsletter getNewsletter(Long id) {
        return newsletterRepository.findById(id)
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext(ErrorContextKeys.ENTITY_TYPE, "newsletter")
                        .addContext(ErrorContextKeys.OPERATION, "getNewsletter")
                        .addContext(ErrorContextKeys.NEWSLETTER_ID, id));
    }

    private List<NewsletterResponse> getCategoryFilteredNewsletters(Long categoryId, List<NewsletterResponse> allNewsletters) {
        return allNewsletters.stream()
                .filter(n -> n.categoryId().equals(categoryId))
                .toList();
    }
}
