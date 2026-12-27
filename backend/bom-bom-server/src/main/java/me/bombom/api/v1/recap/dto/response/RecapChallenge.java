package me.bombom.api.v1.recap.dto.response;

import java.util.List;
import me.bombom.api.v1.badge.domain.BadgeGrade;

public record RecapChallenge(
        int participatedCount,
        int completedCount,
        int attendanceDays,
        int averageAttendanceRate,
        List<Medal> medals
) {
    public record Medal(long challengeId, String title, BadgeGrade grade) {}
}
