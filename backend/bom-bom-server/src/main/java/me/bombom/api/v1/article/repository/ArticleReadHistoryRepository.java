package me.bombom.api.v1.article.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.article.domain.ArticleReadHistory;
import me.bombom.api.v1.league.dto.LeagueKeptWeek;
import me.bombom.api.v1.league.dto.LeaguePlacementCandidate;
import me.bombom.api.v1.league.dto.LeagueRead;
import me.bombom.api.v1.member.dto.CategoryReadCount;
import me.bombom.api.v1.newsletter.dto.NewsletterBirthYearCount;
import me.bombom.api.v1.reading.dto.DailyReadCount;
import me.bombom.api.v1.reading.dto.FrequentReadNewsletter;
import me.bombom.api.v1.reading.dto.MonthlyReadCount;
import me.bombom.api.v1.reading.dto.ReadCountComparison;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArticleReadHistoryRepository extends JpaRepository<ArticleReadHistory, Long> {

    // 기간 내 기록이 기준 편수 이상인지 확인하므로 읽은 순서로 정렬하지 않는다.
    @Query(value = """
            SELECT 1
            FROM article_read_history
            WHERE member_id = :memberId AND read_at >= :start AND read_at < :end
            LIMIT 1 OFFSET :offset
            """, nativeQuery = true)
    Optional<Integer> findReadMarkerAtOffset(
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("offset") int offset
    );

    @Query("""
            SELECT new me.bombom.api.v1.reading.dto.MonthlyReadCount(
                year(h.readAt), month(h.readAt), COUNT(h.id)
            )
            FROM ArticleReadHistory h
            WHERE h.memberId = :memberId AND h.readAt >= :start AND h.readAt < :end
            GROUP BY year(h.readAt), month(h.readAt)
            """)
    List<MonthlyReadCount> countMonthlyReads(
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    Optional<ArticleReadHistory> findByMemberIdAndArticleId(Long memberId, Long articleId);

    int countByMemberId(Long memberId);

    @Query("""
            SELECT MAX(h.readAt)
            FROM ArticleReadHistory h
            WHERE h.memberId = :memberId
            """)
    Optional<LocalDateTime> findLastReadAtByMemberId(@Param("memberId") Long memberId);

    @Query("""
            SELECT new me.bombom.api.v1.member.dto.CategoryReadCount(
                c.id,
                c.name,
                coalesce(nullif(trim(ct.name), ''), c.name),
                COUNT(h.id)
            )
            FROM ArticleReadHistory h
            JOIN Category c ON c.id = h.categoryId
            LEFT JOIN CategoryTranslation ct ON ct.categoryId = c.id
                AND ct.language = :language AND :language <> 'ko'
            WHERE h.memberId = :memberId
              AND h.readAt >= :start
              AND h.readAt < :end
            GROUP BY c.id, c.name, ct.name
            ORDER BY COUNT(h.id) DESC, c.id ASC
            """)
    List<CategoryReadCount> countReadsByCategory(
            @Param("language") String language,
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
            SELECT new me.bombom.api.v1.reading.dto.ReadCountComparison(
                COUNT(CASE WHEN h.readAt >= :thisMonthStart AND h.readAt < :thisMonthEnd THEN h.id ELSE NULL END),
                COUNT(CASE WHEN h.readAt >= :lastMonthStart AND h.readAt < :thisMonthStart THEN h.id ELSE NULL END)
            )
            FROM ArticleReadHistory h
            WHERE h.memberId = :memberId
              AND h.readAt >= :lastMonthStart
              AND h.readAt < :thisMonthEnd
            """)
    ReadCountComparison countMonthlyReadComparison(
            @Param("memberId") Long memberId,
            @Param("lastMonthStart") LocalDateTime lastMonthStart,
            @Param("thisMonthStart") LocalDateTime thisMonthStart,
            @Param("thisMonthEnd") LocalDateTime thisMonthEnd
    );

    @Query("""
            SELECT new me.bombom.api.v1.reading.dto.DailyReadCount(
                day(h.readAt),
                COUNT(h.id)
            )
            FROM ArticleReadHistory h
            WHERE h.memberId = :memberId
              AND h.readAt >= :start
              AND h.readAt < :end
            GROUP BY day(h.readAt)
            """)
    List<DailyReadCount> countDailyReads(
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
            SELECT DISTINCT cast(h.readAt as LocalDate)
            FROM ArticleReadHistory h
            WHERE h.memberId = :memberId
              AND h.readAt >= :start
              AND h.readAt < :end
            """)
    List<LocalDate> findReadDates(
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
            SELECT new me.bombom.api.v1.reading.dto.FrequentReadNewsletter(
                h.newsletterId,
                COALESCE(NULLIF(t.name, ''), n.name),
                n.imageUrl,
                COUNT(h.id)
            )
            FROM ArticleReadHistory h
            LEFT JOIN Newsletter n ON n.id = h.newsletterId
            LEFT JOIN NewsletterTranslation t ON t.newsletterId = n.id
                AND t.language = :language AND :language <> 'ko'
            WHERE h.memberId = :memberId
              AND h.readAt >= :start
              AND h.readAt < :end
              AND (:includeMissing = true OR n.id IS NOT NULL)
            GROUP BY h.newsletterId, n.name, n.imageUrl, t.name
            ORDER BY COUNT(h.id) DESC, h.newsletterId ASC
            LIMIT :limit
            """)
    List<FrequentReadNewsletter> findFrequentReadNewsletters(
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("limit") int limit,
            @Param("includeMissing") boolean includeMissing,
            @Param("language") String language
    );

    @Query("""
            SELECT new me.bombom.api.v1.newsletter.dto.NewsletterBirthYearCount(
                h.newsletterId,
                COALESCE(YEAR(m.birthDate), 0),
                COUNT(h.id)
            )
            FROM ArticleReadHistory h
            JOIN Member m ON m.id = h.memberId
            WHERE h.articleId >= :startId
              AND h.articleId < :endId
            GROUP BY h.newsletterId, COALESCE(YEAR(m.birthDate), 0)
            """)
    List<NewsletterBirthYearCount> countNewsletterReads(
            @Param("startId") long startId,
            @Param("endId") long endId
    );

    @Query("""
            SELECT new me.bombom.api.v1.league.dto.LeaguePlacementCandidate(
                h.memberId,
                COUNT(h.id),
                COALESCE(c.dayCount, 0)
            )
            FROM ArticleReadHistory h
            JOIN Member m ON m.id = h.memberId
            LEFT JOIN ContinueReadingRealtime c ON c.memberId = h.memberId
            WHERE h.readAt >= :start
              AND h.readAt < :end
              AND m.provider <> :excludedProvider
            GROUP BY h.memberId, c.dayCount
            """)
    List<LeaguePlacementCandidate> findLeaguePlacementCandidates(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("excludedProvider") String excludedProvider
    );

    @Query(value = """
            SELECT
                h.member_id AS memberId,
                (DATEDIFF(:weekStartDate, h.read_at) - 1) DIV 7 AS weeksAgo
            FROM article_read_history h
            WHERE h.read_at < :weekStartDate
            GROUP BY h.member_id, weeksAgo
            HAVING COUNT(DISTINCT DATE(h.read_at)) >= :readDays
            """, nativeQuery = true)
    List<LeagueKeptWeek> findLeagueKeptWeeksBefore(
            @Param("weekStartDate") LocalDate weekStartDate,
            @Param("readDays") int readDays
    );

    @Query("""
            SELECT new me.bombom.api.v1.league.dto.LeagueRead(
                h.memberId,
                h.readAt,
                a.arrivedDateTime
            )
            FROM ArticleReadHistory h
            JOIN Member m ON m.id = h.memberId
            LEFT JOIN Article a ON a.id = h.articleId
            WHERE h.readAt >= :start
              AND h.readAt < :end
              AND m.provider <> :excludedProvider
            ORDER BY h.readAt, h.id
            """)
    List<LeagueRead> findLeagueReads(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("excludedProvider") String excludedProvider
    );

    @Modifying
    @Query(value = """
            INSERT IGNORE INTO article_read_history (
                member_id,
                article_id,
                newsletter_id,
                category_id,
                read_at,
                created_at,
                updated_at
            )
            VALUES (
                :memberId,
                :articleId,
                :newsletterId,
                :categoryId,
                :readAt,
                NOW(6),
                NOW(6)
            )
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("memberId") Long memberId,
            @Param("articleId") Long articleId,
            @Param("newsletterId") Long newsletterId,
            @Param("categoryId") Long categoryId,
            @Param("readAt") LocalDateTime readAt
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM ArticleReadHistory h
            WHERE h.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);
}
