package me.bombom.api.v1.reading.dto.response;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RookieReadingRankingResponse(

        @NotNull
        List<RookieReadingRankResponse> data
) {
}
