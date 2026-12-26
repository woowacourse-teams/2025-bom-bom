package me.bombom.api.v1.newsletter.dto;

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
}
