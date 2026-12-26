package me.bombom.api.v1.league.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.dto.LeagueMemberProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeagueMemberRepository extends JpaRepository<LeagueMember, Long> {

    boolean existsByWeekIdAndMemberId(Long weekId, Long memberId);

    Optional<LeagueMember> findByWeekIdAndMemberId(Long weekId, Long memberId);

    List<LeagueMember> findAllByWeekId(Long weekId);

    List<LeagueMember> findAllByGroupId(Long groupId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT m
            FROM LeagueMember m
            WHERE m.weekId = :weekId
              AND m.memberId = :memberId
            """)
    Optional<LeagueMember> findByWeekIdAndMemberIdForUpdate(
            @Param("weekId") Long weekId,
            @Param("memberId") Long memberId
    );

    @Query("""
            SELECT new me.bombom.api.v1.league.dto.LeagueMemberProfile(
                m.id,
                m.nickname,
                s.level
            )
            FROM Member m
            LEFT JOIN Pet p ON p.memberId = m.id
            LEFT JOIN Stage s ON s.id = p.stageId
            WHERE m.id IN :memberIds
            """)
    List<LeagueMemberProfile> findProfiles(@Param("memberIds") Collection<Long> memberIds);

    /**
     * 같은 날 여러 서버에서 동시에 불러도 요일 비트를 먼저 켠 한 번만 XP를 받는다.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE league_member
            SET visit_mask = visit_mask | :visitBit,
                score = score + :visitXp,
                reached_at = GREATEST(reached_at, :visitedAt)
            WHERE week_id = :weekId
              AND member_id = :memberId
              AND visit_mask & :visitBit = 0
            """, nativeQuery = true)
    int recordVisit(
            @Param("weekId") Long weekId,
            @Param("memberId") Long memberId,
            @Param("visitBit") int visitBit,
            @Param("visitXp") int visitXp,
            @Param("visitedAt") LocalDateTime visitedAt
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM LeagueMember m
            WHERE m.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);
}
