package me.bombom.api.v1.newsletter.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.domain.NewsletterRanking;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingAgeGroup;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingSort;
import me.bombom.api.v1.newsletter.dto.NewsletterRankFlat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NewsletterRankingRepository extends JpaRepository<NewsletterRanking, Long> {

    boolean existsByRankedDate(LocalDate rankedDate);

    @Query("SELECT MAX(r.rankedDate) FROM NewsletterRanking r")
    Optional<LocalDate> findLastRankedDate();

    @Query("""
            SELECT MAX(r.rankedDate)
            FROM NewsletterRanking r
            WHERE r.rankedDate < :rankedDate
            """)
    Optional<LocalDate> findLastRankedDateBefore(@Param("rankedDate") LocalDate rankedDate);

    @Query("""
            SELECT new me.bombom.api.v1.newsletter.dto.NewsletterRankFlat(
                n.id,
                COALESCE(t.name, n.name),
                n.imageUrl,
                coalesce(nullif(trim(ct.name), ''), c.name),
                d.subscribeUrl,
                n.source,
                r.rankOrder,
                p.rankOrder,
                CASE WHEN s.id IS NULL THEN false ELSE true END
            )
            FROM NewsletterRanking r
            JOIN Newsletter n ON n.id = r.newsletterId
            JOIN Category c ON c.id = n.categoryId
            JOIN NewsletterDetail d ON d.id = n.detailId
            LEFT JOIN CategoryTranslation ct ON ct.categoryId = c.id
                AND ct.language = :language AND :language <> 'ko'
            LEFT JOIN NewsletterTranslation t ON t.newsletterId = n.id
                AND t.language = :language AND :language <> 'ko'
            LEFT JOIN NewsletterRanking p ON p.newsletterId = r.newsletterId
                AND p.sortType = r.sortType
                AND p.ageGroup = r.ageGroup
                AND p.rankedDate = :previousRankedDate
            LEFT JOIN Subscribe s ON s.newsletterId = n.id AND s.memberId = :memberId
            WHERE r.rankedDate = :rankedDate
              AND r.sortType = :sortType
              AND r.ageGroup = :ageGroup
              AND n.status = :status
            ORDER BY r.rankOrder, n.name
            LIMIT :limit
            """)
    List<NewsletterRankFlat> findRanking(
            @Param("rankedDate") LocalDate rankedDate,
            @Param("previousRankedDate") LocalDate previousRankedDate,
            @Param("sortType") NewsletterRankingSort sortType,
            @Param("ageGroup") NewsletterRankingAgeGroup ageGroup,
            @Param("status") NewsletterPublicationStatus status,
            @Param("memberId") Long memberId,
            @Param("language") String language,
            @Param("limit") int limit
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM NewsletterRanking r
            WHERE r.rankedDate < :rankedDate
            """)
    void bulkDeleteBefore(@Param("rankedDate") LocalDate rankedDate);
}
