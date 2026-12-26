package me.bombom.api.v1.badge.repository;

import java.util.Collection;
import java.util.List;
import me.bombom.api.v1.badge.domain.Badge;
import me.bombom.api.v1.badge.dto.MemberBadgesFlat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BadgeRepository extends JpaRepository<Badge, Long> {

    int countByMemberId(Long memberId);

    @Query(value = """
            SELECT
                m.id AS memberId,
                rb.badge_grade AS rankingBadgeGrade,
                rb.period_year AS rankingBadgeYear,
                rb.period_month AS rankingBadgeMonth,
                cb_latest.badge_grade AS challengeBadgeGrade,
                cb_latest.challenge_name AS challengeBadgeName,
                cb_latest.challenge_generation AS challengeBadgeGeneration,
                sb_latest.streak_day_count AS streakDayCount
            FROM member m
            LEFT JOIN badge rb ON rb.member_id = m.id
                AND rb.badge_category = 'RANKING'
                AND rb.period_year = :lastMonthYear
                AND rb.period_month = :lastMonthValue
            LEFT JOIN LATERAL (
                SELECT cb.badge_grade, cb.challenge_name, cb.challenge_generation
                FROM badge cb
                WHERE cb.member_id = m.id
                    AND cb.badge_category = 'CHALLENGE'
                ORDER BY cb.created_at DESC
                LIMIT 1
            ) cb_latest ON true
            LEFT JOIN LATERAL (
                SELECT sb.streak_day_count
                FROM badge sb
                WHERE sb.member_id = m.id
                    AND sb.badge_category = 'STREAK'
                ORDER BY sb.streak_day_count DESC,
                sb.created_at DESC
                LIMIT 1
            ) sb_latest ON true
            WHERE m.id IN (:memberIds)
            """, nativeQuery = true)
    List<MemberBadgesFlat> findRepresentativeBadges(
            @Param("memberIds") Collection<Long> memberIds,
            @Param("lastMonthYear") int lastMonthYear,
            @Param("lastMonthValue") int lastMonthValue
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM Badge b
            WHERE b.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(Long memberId);
}
