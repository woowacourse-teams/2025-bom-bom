package me.bombom.api.v1.badge.dto.response;

import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.badge.domain.StreakBadgeTier;
import me.bombom.api.v1.badge.dto.RepresentativeBadges;

public record StreakBadgeResponse(

        @NotNull
        StreakBadgeTier tier
) {

    public static StreakBadgeResponse from(RepresentativeBadges badges) {
        if (badges.hasStreakBadge()) {
            return StreakBadgeTier.from(badges.streakDayCount())
                    .map(StreakBadgeResponse::new)
                    .orElse(null);
        }
        return null;
    }
}
