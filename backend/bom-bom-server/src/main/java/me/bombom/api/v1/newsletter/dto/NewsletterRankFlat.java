package me.bombom.api.v1.newsletter.dto;

import me.bombom.api.v1.newsletter.domain.CategoryTranslation;
import me.bombom.api.v1.newsletter.domain.NewsletterSource;

public record NewsletterRankFlat(

        Long newsletterId,
        String name,
        String imageUrl,
        String category,
        String subscribeUrl,
        NewsletterSource source,
        int rank,
        Integer previousRank,
        boolean isSubscribed
) {

    public NewsletterRankFlat(
            Long newsletterId,
            String name,
            String imageUrl,
            String originalCategory,
            String translatedCategory,
            String subscribeUrl,
            NewsletterSource source,
            int rank,
            Integer previousRank,
            boolean isSubscribed
    ) {
        this(
                newsletterId, name, imageUrl,
                CategoryTranslation.displayName(originalCategory, translatedCategory),
                subscribeUrl, source, rank, previousRank, isSubscribed
        );
    }
}
