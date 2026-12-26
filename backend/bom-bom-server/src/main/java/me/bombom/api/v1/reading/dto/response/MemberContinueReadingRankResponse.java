package me.bombom.api.v1.reading.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.reading.dto.ContinueReadingRankFlat;

public record MemberContinueReadingRankResponse(

        @NotNull
        String nickname,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        long rank,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int dayCount,

        @Schema(description = "이번 주 리그 단계. 리그에 참여하지 않으면 null")
        LeagueTier leagueTier,

        BadgesResponse badges,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        StreakShieldResponse streakShield
) {

    public static MemberContinueReadingRankResponse of(
            ContinueReadingRankFlat flat,
            StreakShieldResponse streakShield
    ) {
        return new MemberContinueReadingRankResponse(
                flat.nickname(),
                flat.rank(),
                flat.dayCount(),
                LeagueTier.ofNullable(flat.leagueTier()),
                BadgesResponse.from(flat),
                streakShield
        );
    }
}
