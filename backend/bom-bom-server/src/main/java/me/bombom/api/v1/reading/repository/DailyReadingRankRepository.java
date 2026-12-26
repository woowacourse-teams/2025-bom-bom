package me.bombom.api.v1.reading.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import me.bombom.api.v1.reading.domain.DailyReadingRank;
import me.bombom.api.v1.reading.domain.ReadingRankingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DailyReadingRankRepository extends JpaRepository<DailyReadingRank, Long> {

    boolean existsByRankingTypeAndRankedDate(ReadingRankingType rankingType, LocalDate rankedDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            INSERT INTO daily_reading_rank (ranking_type, ranked_date, member_id, rank_order)
            SELECT
                'MONTHLY',
                :rankedDate,
                r.member_id,
                RANK() OVER (ORDER BY r.current_count DESC)
            FROM monthly_reading_realtime r
            WHERE r.current_count > 0
            """, nativeQuery = true)
    void saveMonthlyRanks(@Param("rankedDate") LocalDate rankedDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            INSERT INTO daily_reading_rank (ranking_type, ranked_date, member_id, rank_order)
            SELECT
                'CONTINUE',
                :rankedDate,
                r.member_id,
                RANK() OVER (ORDER BY r.day_count DESC)
            FROM continue_reading_realtime r
            WHERE r.day_count > 0
            """, nativeQuery = true)
    void saveContinueRanks(@Param("rankedDate") LocalDate rankedDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            INSERT INTO daily_reading_rank (ranking_type, ranked_date, member_id, rank_order)
            SELECT
                'ROOKIE',
                :rankedDate,
                ranked.member_id,
                ranked.rank_order
            FROM (
            """ + MonthlyReadingRealtimeRepository.ROOKIE_RANKS + """
            ) ranked
            """, nativeQuery = true)
    void saveRookieRanks(
            @Param("rankedDate") LocalDate rankedDate,
            @Param("joinedFrom") LocalDateTime joinedFrom
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM DailyReadingRank r
            WHERE r.rankedDate <> :rankedDate
            """)
    void bulkDeleteAllExcept(@Param("rankedDate") LocalDate rankedDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM DailyReadingRank r
            WHERE r.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);
}
