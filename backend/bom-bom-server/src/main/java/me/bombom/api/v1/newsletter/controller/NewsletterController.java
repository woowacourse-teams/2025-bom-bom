package me.bombom.api.v1.newsletter.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.CountryCode;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingAgeGroup;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingSort;
import me.bombom.api.v1.newsletter.dto.CategoryNameResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterRankingResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterWithDetailResponse;
import me.bombom.api.v1.newsletter.dto.NewslettersResponse;
import me.bombom.api.v1.newsletter.service.NewsletterRankingService;
import me.bombom.api.v1.newsletter.service.NewsletterService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/newsletters")
public class NewsletterController implements NewsletterControllerApi {

    private final NewsletterService newsletterService;
    private final NewsletterRankingService newsletterRankingService;

    @Override
    @GetMapping("/categories")
    public List<CategoryNameResponse> getCategoryNames(@RequestParam(defaultValue = "ko") String language) {
        return newsletterService.getCategoryNames(Language.fromQuery(language));
    }

    @Override
    @GetMapping
    public NewslettersResponse getNewsletters(
            @LoginMember(anonymous = true, allowInvalidToken = true) Long memberId,
            @RequestParam(required = false, defaultValue = "false") boolean includeSuspended,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false, defaultValue = "ko") String language,
            @RequestParam(required = false) String publicationCountry
    ) {
        return newsletterService.getNewsletters(
                memberId,
                includeSuspended,
                categoryId,
                Language.fromQuery(language),
                CountryCode.fromQuery(publicationCountry)
        );
    }

    @Override
    @GetMapping("/ranking")
    public NewsletterRankingResponse getNewsletterRanking(
            @LoginMember(anonymous = true, allowInvalidToken = true) Long memberId,
            @RequestParam NewsletterRankingSort sort,
            @RequestParam(required = false, defaultValue = "ALL") NewsletterRankingAgeGroup ageGroup,
            @RequestParam(required = false, defaultValue = "ko") String language,
            @RequestParam(required = false, defaultValue = DEFAULT_RANKING_LIMIT)
            @Positive(message = "limit는 1 이상의 값이어야 합니다.")
            @Max(value = MAX_RANKING_LIMIT, message = RANKING_LIMIT_MESSAGE)
            int limit
    ) {
        return newsletterRankingService.getRanking(
                memberId,
                sort,
                ageGroup,
                Language.fromQuery(language),
                limit
        );
    }

    @Override
    @GetMapping("/{id}")
    public NewsletterWithDetailResponse getNewsletterWithDetail(
            @LoginMember(anonymous = true) Long memberId,
            @PathVariable @Positive(message = "id는 1 이상의 값이어야 합니다.") Long id,
            @RequestParam(required = false, defaultValue = "ko") String language
    ) {
        return newsletterService.getNewsletterWithDetail(
                id,
                memberId,
                Language.fromQuery(language)
        );
    }
}
