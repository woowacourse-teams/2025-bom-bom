package me.bombom.api.v1.reading.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.reading.domain.MonthlyReadingRealtime;
import me.bombom.api.v1.reading.dto.RookieReadingRankFlat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MonthlyReadingRealtimeRepository extends JpaRepository<MonthlyReadingRealtime, Long> {

    /**
     * 가입한 날부터 읽은 수로 매긴 순위. 지난달까지는 yearly_reading에, 이번 달은 monthly_reading_realtime에 쌓인다.
     */
    String ROOKIE_RANKS = """
            SELECT
                m.id AS member_id,
                m.nickname,
                m.created_at AS joined_at,
                CAST(mr.current_count + COALESCE(yr.read_count, 0) AS SIGNED) AS read_count,
                RANK() OVER (ORDER BY mr.current_count + COALESCE(yr.read_count, 0) DESC) AS rank_order
            FROM member m
            JOIN monthly_reading_realtime mr ON mr.member_id = m.id
            LEFT JOIN LATERAL (
                SELECT SUM(y.current_count) AS read_count
                FROM yearly_reading y
                WHERE y.member_id = m.id
            ) yr ON true
            WHERE m.created_at >= :joinedFrom
                AND mr.current_count + COALESCE(yr.read_count, 0) > 0
            """;

    Optional<MonthlyReadingRealtime> findByMemberId(Long memberId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE MonthlyReadingRealtime mrr SET mrr.currentCount = 0")
    void bulkResetAllCurrentCount();

    @Query(value = """
            SELECT
                ranked.member_id AS memberId,
                ranked.nickname AS nickname,
                ranked.rank_order AS `rank`,
                ranked.read_count AS readCount,
                CAST(DATEDIFF(:today, ranked.joined_at) + 1 AS SIGNED) AS joinedDays,
                pr.rank_order AS previousRank
            FROM (
            """ + ROOKIE_RANKS + """
            ) ranked
            LEFT JOIN daily_reading_rank pr ON pr.member_id = ranked.member_id
                AND pr.ranking_type = 'ROOKIE'
                AND pr.ranked_date = :previousRankedDate
            ORDER BY ranked.rank_order, ranked.nickname
            LIMIT :limit
            """, nativeQuery = true)
    List<RookieReadingRankFlat> findRookieRanking(
            @Param("today") LocalDate today,
            @Param("joinedFrom") LocalDateTime joinedFrom,
            @Param("previousRankedDate") LocalDate previousRankedDate,
            @Param("limit") int limit
    );

    void deleteByMemberId(Long memberId);
}
