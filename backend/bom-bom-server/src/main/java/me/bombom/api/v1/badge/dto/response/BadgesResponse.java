package me.bombom.api.v1.badge.dto.response;

import me.bombom.api.v1.badge.dto.RepresentativeBadges;

public record BadgesResponse(
        MonthlyRankingBadgeResponse monthlyRanking,
        ChallengeBadgeResponse challenge,
        StreakBadgeResponse streak
) {

    public static BadgesResponse from(RepresentativeBadges badges) {
        MonthlyRankingBadgeResponse monthlyRanking = MonthlyRankingBadgeResponse.from(badges);
        ChallengeBadgeResponse challenge = ChallengeBadgeResponse.from(badges);
        StreakBadgeResponse streak = StreakBadgeResponse.from(badges);
        if (monthlyRanking == null && challenge == null && streak == null) {
            return null;
        }
        return new BadgesResponse(monthlyRanking, challenge, streak);
    }
}
