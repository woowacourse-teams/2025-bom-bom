package me.bombom.api.v1.challenge.dto;

import java.time.LocalDate;
import me.bombom.api.v1.badge.domain.BadgeGrade;

public record ChallengeParticipationFlat(
        long participantId,
        long challengeId,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        int completedDays,
        int totalDays,
        boolean isSurvived,
        BadgeGrade badgeGrade
) {}
