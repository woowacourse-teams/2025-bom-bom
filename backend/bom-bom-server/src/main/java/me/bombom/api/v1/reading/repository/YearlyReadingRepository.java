package me.bombom.api.v1.reading.repository;

import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.reading.domain.YearlyReading;
import me.bombom.api.v1.reading.dto.YearlyReadingRankFlat;
import me.bombom.api.v1.reading.dto.YearlyReadingTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface YearlyReadingRepository extends JpaRepository<YearlyReading, Long> {

    /**
     * 회원마다 그 해에 읽은 수. 지난달까지는 yearly_reading에, 이번 달은 monthly_reading_realtime에 쌓인다.
     */
    String YEARLY_READ_COUNTS = """
            SELECT
                counted.member_id,
                CAST(SUM(counted.read_count) AS SIGNED) AS read_count
            FROM (
                SELECT y.member_id, y.current_count AS read_count
                FROM yearly_reading y
                WHERE y.reading_year = :year
                    AND y.current_count > 0
                UNION ALL
                SELECT r.member_id, r.current_count
                FROM monthly_reading_realtime r
                WHERE :includesThisMonth
                    AND r.current_count > 0
            ) counted
            GROUP BY counted.member_id
            """;

    Optional<YearlyReading> findByMemberIdAndReadingYear(Long memberId, int year);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE YearlyReading yr
        SET yr.currentCount = yr.currentCount + :monthlyCount
        WHERE yr.memberId = :memberId AND yr.readingYear = :targetYear
    """)
    int bulkIncreaseMonthlyCountToYearly(@Param("memberId") Long memberId, @Param("monthlyCount") int monthlyCount, @Param("targetYear") int targetYear);

    @Query(value = """
            SELECT
                ranked.member_id AS memberId,
                m.nickname AS nickname,
                ranked.rank_order AS `rank`,
                ranked.read_count AS readCount
            FROM (
                SELECT
                    reader.member_id,
                    reader.read_count,
                    RANK() OVER (ORDER BY reader.read_count DESC) AS rank_order
                FROM (
            """ + YEARLY_READ_COUNTS + """
                ) reader
            ) ranked
            JOIN member m ON m.id = ranked.member_id
            ORDER BY ranked.rank_order, m.nickname
            LIMIT :limit
            """, nativeQuery = true)
    List<YearlyReadingRankFlat> findYearlyRanking(
            @Param("year") int year,
            @Param("includesThisMonth") boolean includesThisMonth,
            @Param("limit") int limit
    );

    @Query(value = """
            SELECT
                COUNT(*) AS readerCount,
                CAST(COALESCE(SUM(reader.read_count), 0) AS SIGNED) AS readCount
            FROM (
            """ + YEARLY_READ_COUNTS + """
            ) reader
            """, nativeQuery = true)
    YearlyReadingTotal findYearlyTotal(
            @Param("year") int year,
            @Param("includesThisMonth") boolean includesThisMonth
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM YearlyReading y WHERE y.memberId = :memberId")
    void bulkDeleteByMemberId(Long memberId);
}
