package me.bombom.api.v1.badge.dto;

/**
 * 순위 옆에 보여 줄 대표 배지. 독서왕 순위 조회 결과마다 같은 이름의 컬럼으로 붙는다.
 */
public interface RepresentativeBadges {

    String rankingBadgeGrade();

    Integer rankingBadgeYear();

    Integer rankingBadgeMonth();

    String challengeBadgeGrade();

    String challengeBadgeName();

    Integer challengeBadgeGeneration();

    Integer streakDayCount();

    default boolean hasRankingBadge() {
        return rankingBadgeGrade() != null && rankingBadgeYear() != null && rankingBadgeMonth() != null;
    }

    default boolean hasChallengeBadge() {
        return challengeBadgeGrade() != null && challengeBadgeName() != null && challengeBadgeGeneration() != null;
    }

    default boolean hasStreakBadge() {
        return streakDayCount() != null;
    }
}
