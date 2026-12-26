package me.bombom.api.v1.newsletter.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.newsletter.domain.NewsletterDailyReceipt;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.dto.NewsletterBirthYearCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NewsletterDailyReceiptRepository extends JpaRepository<NewsletterDailyReceipt, Long> {

    @Query("SELECT MAX(r.arrivedDate) FROM NewsletterDailyReceipt r")
    Optional<LocalDate> findLastArrivedDate();

    /**
     * 남아 있는 글에, 이미 읽고 지운 글을 읽은 기록에서 더해 받은 글을 센다.
     * 글 본문까지 읽으면 DB 메모리를 크게 쓰므로 인덱스만 읽도록 지정한다.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            INSERT INTO newsletter_daily_receipt (arrived_date, newsletter_id, birth_year, received_count)
            SELECT
                :arrivedDate,
                received.newsletter_id,
                COALESCE(YEAR(m.birth_date), 0) AS birth_year,
                COUNT(*)
            FROM (
                SELECT a.id, a.member_id, a.newsletter_id
                FROM article a FORCE INDEX (idx_article_member_newsletter)
                WHERE a.id >= :startId
                    AND a.id < :endId
                UNION
                SELECT h.article_id, h.member_id, h.newsletter_id
                FROM article_read_history h
                WHERE h.article_id >= :startId
                    AND h.article_id < :endId
            ) received
            JOIN member m ON m.id = received.member_id
            GROUP BY received.newsletter_id, birth_year
            """, nativeQuery = true)
    void saveReceipts(
            @Param("arrivedDate") LocalDate arrivedDate,
            @Param("startId") long startId,
            @Param("endId") long endId
    );

    @Query("""
            SELECT new me.bombom.api.v1.newsletter.dto.NewsletterBirthYearCount(
                r.newsletterId,
                r.birthYear,
                SUM(r.receivedCount)
            )
            FROM NewsletterDailyReceipt r
            JOIN Newsletter n ON n.id = r.newsletterId
            WHERE r.arrivedDate >= :startDate
              AND n.status = :status
            GROUP BY r.newsletterId, r.birthYear
            """)
    List<NewsletterBirthYearCount> countReceived(
            @Param("startDate") LocalDate startDate,
            @Param("status") NewsletterPublicationStatus status
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM NewsletterDailyReceipt r
            WHERE r.arrivedDate < :startDate
            """)
    void bulkDeleteBefore(@Param("startDate") LocalDate startDate);
}
