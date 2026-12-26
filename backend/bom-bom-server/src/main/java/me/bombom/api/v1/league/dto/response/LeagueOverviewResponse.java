package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.dto.LeagueGroupSize;

public record LeagueOverviewResponse(

        @Schema(description = "리그가 열렸는지. false면 startDate에 처음 열린다", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean opened,

        @Schema(description = "이번 주 월요일")
        @NotNull
        LocalDate startDate,

        @Schema(description = "이번 주 일요일. 이날 24시에 마감한다")
        @NotNull
        LocalDate endDate,

        @Schema(description = "오늘을 뺀 남은 날 수. 일요일이면 0", requiredMode = Schema.RequiredMode.REQUIRED)
        int daysLeft,

        @Schema(description = "새싹부터 다이아몬드까지 여덟 단계")
        @NotNull
        List<LeagueTierResponse> tiers
) {

    public static LeagueOverviewResponse of(
            LeagueWeek week,
            LocalDate today,
            List<LeagueGroupSize> groupSizes
    ) {
        return new LeagueOverviewResponse(
                true,
                week.getStartDate(),
                week.getEndDate(),
                week.countDaysLeft(today),
                LeagueTierResponse.from(groupSizes)
        );
    }

    public static LeagueOverviewResponse beforeOpen(LocalDate firstStartDate) {
        return new LeagueOverviewResponse(
                false,
                firstStartDate,
                LeagueWeek.endDateOf(firstStartDate),
                0,
                LeagueTierResponse.from(List.of())
        );
    }
}
