package me.bombom.api.v1.reading.dto;

import me.bombom.api.v1.badge.dto.RepresentativeBadges;

public record MonthlyReadingRankFlat(

                Long memberId,
                String nickname,
                long rank,
                int monthlyReadCount,
                long nextRankDifference,
                String rankingBadgeGrade,
                Integer rankingBadgeYear,
                Integer rankingBadgeMonth,
                String challengeBadgeGrade,
                String challengeBadgeName,
                Integer challengeBadgeGeneration,
                Integer streakDayCount,
                String leagueTier,
                Long previousRank
) implements RepresentativeBadges {
}
