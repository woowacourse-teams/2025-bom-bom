package me.bombom.api.v1.newsletter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record NewsletterRankingResponse(

        @Schema(description = "순위를 매긴 날. 아직 한 번도 매기지 않았으면 null")
        LocalDate rankedDate,

        @NotNull
        List<NewsletterRankResponse> data
) {

    public static NewsletterRankingResponse empty() {
        return new NewsletterRankingResponse(null, List.of());
    }
}
