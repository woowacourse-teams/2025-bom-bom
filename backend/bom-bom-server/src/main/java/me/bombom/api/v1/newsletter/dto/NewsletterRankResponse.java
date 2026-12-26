package me.bombom.api.v1.newsletter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.common.PreviousRanks;
import me.bombom.api.v1.common.RankChange;
import me.bombom.api.v1.newsletter.domain.NewsletterSource;

public record NewsletterRankResponse(

        @NotNull
        Long newsletterId,

        @NotNull
        String name,

        @NotNull
        String imageUrl,

        @NotNull
        String category,

        @NotNull
        String subscribeUrl,

        @NotNull
        NewsletterSource source,

        @Schema(requiredMode = RequiredMode.REQUIRED)
        int rank,

        @Schema(description = "어제보다 오른 계단 수. 내려갔으면 음수, 견줄 어제 순위가 없으면 null")
        Long rankChange,

        @Schema(description = "어제까지 순위에 없다가 새로 들어왔는지", requiredMode = RequiredMode.REQUIRED)
        boolean isNew,

        @Schema(description = "로그인한 회원이 구독 중인지", requiredMode = RequiredMode.REQUIRED)
        boolean isSubscribed
) {

    public static NewsletterRankResponse of(NewsletterRankFlat flat, PreviousRanks previousRanks) {
        Long previousRank = flat.previousRank() == null ? null : flat.previousRank().longValue();
        RankChange rankChange = previousRanks.compare(flat.rank(), previousRank);
        return new NewsletterRankResponse(
                flat.newsletterId(),
                flat.name(),
                flat.imageUrl(),
                flat.category(),
                flat.subscribeUrl(),
                flat.source(),
                flat.rank(),
                rankChange.steps(),
                rankChange.isNew(),
                flat.isSubscribed()
        );
    }
}
