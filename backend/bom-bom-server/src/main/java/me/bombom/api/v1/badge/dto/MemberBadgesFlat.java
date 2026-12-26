package me.bombom.api.v1.badge.dto;

public record MemberBadgesFlat(

        Long memberId,
        String rankingBadgeGrade,
        Integer rankingBadgeYear,
        Integer rankingBadgeMonth,
        String challengeBadgeGrade,
        String challengeBadgeName,
        Integer challengeBadgeGeneration,
        Integer streakDayCount
) implements RepresentativeBadges {
}
