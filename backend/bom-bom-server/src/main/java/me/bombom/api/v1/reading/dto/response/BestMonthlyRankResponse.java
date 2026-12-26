package me.bombom.api.v1.reading.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import me.bombom.api.v1.reading.domain.BestMonthlyRank;

public record BestMonthlyRankResponse(

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        long rank,

        @NotNull
        @Schema(description = "그 순위를 한 달. 이른 달부터", example = "[7, 9, 10]")
        List<Integer> months
) {

    public static BestMonthlyRankResponse from(BestMonthlyRank bestMonthlyRank) {
        if (bestMonthlyRank == null) {
            return null;
        }
        return new BestMonthlyRankResponse(bestMonthlyRank.rank(), bestMonthlyRank.months());
    }
}
