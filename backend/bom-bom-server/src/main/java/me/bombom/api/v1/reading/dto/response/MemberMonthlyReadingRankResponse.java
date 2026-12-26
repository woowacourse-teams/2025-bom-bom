package me.bombom.api.v1.reading.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.reading.dto.MonthlyReadingRankFlat;

public record MemberMonthlyReadingRankResponse(

        @NotNull
        String nickname,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        long rank,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int monthlyReadCount,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        long nextRankDifference,

        @Schema(description = "이번 주 리그 단계. 리그에 참여하지 않으면 null")
        LeagueTier leagueTier,

        BadgesResponse badges
) {

    public static MemberMonthlyReadingRankResponse from(MonthlyReadingRankFlat flat) {
        return new MemberMonthlyReadingRankResponse(
                flat.nickname(),
                flat.rank(),
                flat.monthlyReadCount(),
                flat.nextRankDifference(),
                LeagueTier.ofNullable(flat.leagueTier()),
                BadgesResponse.from(flat));
    }
}
