package me.bombom.api.v1.badge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.badge.domain.BadgeGrade;
import me.bombom.api.v1.badge.dto.RepresentativeBadges;

public record MonthlyRankingBadgeResponse(

        @NotNull
        BadgeGrade grade,

        @Schema(required = true)
        int year,

        @Schema(required = true)
        int month
) {

    public static MonthlyRankingBadgeResponse from(RepresentativeBadges badges) {
        if (badges.hasRankingBadge()) {
            return new MonthlyRankingBadgeResponse(
                    BadgeGrade.valueOf(badges.rankingBadgeGrade()),
                    badges.rankingBadgeYear(),
                    badges.rankingBadgeMonth()
            );
        }
        return null;
    }
}
