package me.bombom.api.v1.bomi.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiItemUnlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BomiItemUnlockRepository extends JpaRepository<BomiItemUnlock, Long> {

    @Query(value = """
            SELECT member_id FROM continue_reading_realtime
            WHERE member_id IN (:memberIds) AND max_day_count >= :threshold
            """, nativeQuery = true)
    List<Long> findMemberIdsWithMaxStreakAtLeast(
            @Param("memberIds") Collection<Long> memberIds,
            @Param("threshold") int threshold
    );

    @Query(value = """
            SELECT cp.member_id FROM challenge_participant cp
            JOIN challenge c ON c.id = cp.challenge_id
            WHERE cp.member_id IN (:memberIds) AND c.start_date <= :today
            GROUP BY cp.member_id
            HAVING COUNT(*) >= :threshold
            """, nativeQuery = true)
    List<Long> findMemberIdsWithStartedChallengeCountAtLeast(
            @Param("memberIds") Collection<Long> memberIds,
            @Param("threshold") int threshold,
            @Param("today") LocalDate today
    );

    /**
     * 챌린지 배지는 수료(동메달 이상)한 챌린지마다 하나씩 발급되므로 수료 횟수로 쓴다.
     */
    @Query(value = """
            SELECT member_id FROM badge
            WHERE member_id IN (:memberIds) AND badge_category = 'CHALLENGE'
            GROUP BY member_id
            HAVING COUNT(*) >= :threshold
            """, nativeQuery = true)
    List<Long> findMemberIdsWithChallengeBadgeCountAtLeast(
            @Param("memberIds") Collection<Long> memberIds,
            @Param("threshold") int threshold
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM BomiItemUnlock u
            WHERE u.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);
}
