package me.bombom.api.v1.newsletter.dto;

import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.newsletter.domain.Category;
import me.bombom.api.v1.newsletter.domain.CategoryTranslation;
import me.bombom.api.v1.newsletter.domain.Newsletter;
import me.bombom.api.v1.newsletter.domain.NewsletterDetail;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.domain.NewsletterSource;

public record NewsletterWithDetailResponse(

        @NotNull
        String name,

        @NotNull
        String description,

        @NotNull
        String imageUrl,

        @NotNull
        Long categoryId,

        @NotNull
        String category,

        @NotNull
        NewsletterPublicationStatus status,

        @NotNull
        NewsletterSource source,

        @NotNull
        String publicationCountry,

        @NotNull
        String mainPageUrl,

        @NotNull
        String subscribeUrl,

        @NotNull
        String issueCycle,

        String previousNewsletterUrl,

        String subscribeMethod,

        boolean isSubscribed
) {

    public NewsletterWithDetailResponse(
            String name,
            String description,
            String imageUrl,
            Long categoryId,
            String originalCategory,
            String translatedCategory,
            NewsletterPublicationStatus status,
            NewsletterSource source,
            String publicationCountry,
            String mainPageUrl,
            String subscribeUrl,
            String issueCycle,
            String previousNewsletterUrl,
            String subscribeMethod,
            boolean isSubscribed
    ) {
        this(
                name, description, imageUrl, categoryId,
                CategoryTranslation.displayName(originalCategory, translatedCategory),
                status, source, publicationCountry, mainPageUrl, subscribeUrl,
                issueCycle, previousNewsletterUrl, subscribeMethod, isSubscribed
        );
    }

    public static NewsletterWithDetailResponse of(
            Newsletter newsletter,
            NewsletterDetail newsletterDetail,
            Category category,
            boolean isSubscribed
    ) {
        return new NewsletterWithDetailResponse(
                newsletter.getName(),
                newsletter.getDescription(),
                newsletter.getImageUrl(),
                category.getId(),
                category.getName(),
                newsletter.getStatus(),
                newsletter.getSource(),
                newsletter.getPublicationCountry(),
                newsletterDetail.getMainPageUrl(),
                newsletterDetail.getSubscribeUrl(),
                newsletterDetail.getIssueCycle(),
                newsletterDetail.getPreviousNewsletterUrl(),
                newsletterDetail.getSubscribeMethod(),
                isSubscribed
        );
    }
}
