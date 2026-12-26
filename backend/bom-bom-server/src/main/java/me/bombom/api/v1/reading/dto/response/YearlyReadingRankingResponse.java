package me.bombom.api.v1.reading.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.reading.domain.YearlyRankingPeriod;
import me.bombom.api.v1.reading.dto.YearlyReadingTotal;

public record YearlyReadingRankingResponse(

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int year,

        @NotNull
        @Schema(description = "이날까지 읽은 수로 매긴 순위")
        LocalDate baseDate,

        @Schema(description = "한 해가 끝나 순위가 더 바뀌지 않는지", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean isClosed,

        @Schema(description = "그 해에 하나라도 읽은 회원 수", requiredMode = Schema.RequiredMode.REQUIRED)
        long readerCount,

        @Schema(description = "그 해에 모든 회원이 읽은 수", requiredMode = Schema.RequiredMode.REQUIRED)
        long readCount,

        @NotNull
        List<YearlyReadingRankResponse> data
) {

    public static YearlyReadingRankingResponse of(
            YearlyRankingPeriod period,
            YearlyReadingTotal total,
            List<YearlyReadingRankResponse> data
    ) {
        return new YearlyReadingRankingResponse(
                period.year(),
                period.baseDate(),
                period.isClosed(),
                total.readerCount(),
                total.readCount(),
                data
        );
    }
}
