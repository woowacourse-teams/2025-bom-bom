package me.bombom.api.v1.newsletter.repository;

import java.util.Optional;
import me.bombom.api.v1.newsletter.domain.Newsletter;
import me.bombom.api.v1.newsletter.domain.NewsletterSource;
import me.bombom.api.v1.newsletter.dto.NewsletterWithDetailResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NewsletterRepository extends JpaRepository<Newsletter, Long>, CustomNewsletterRepository {

    Optional<Newsletter> findBySource(NewsletterSource source);

    @Query("""
        SELECT new me.bombom.api.v1.newsletter.dto.NewsletterWithDetailResponse(
            coalesce(t.name, n.name),
            coalesce(t.description, n.description),
            n.imageUrl,
            c.id,
            c.name, ct.name,
            n.status,
            n.source,
            n.publicationCountry,
            d.mainPageUrl,
            d.subscribeUrl,
            d.issueCycle,
            d.previousNewsletterUrl,
            d.subscribeMethod,
            CASE
                WHEN :memberId IS NULL THEN false
                WHEN s.id IS NULL THEN false
                ELSE true
            END
        )
        FROM Newsletter n
        JOIN NewsletterDetail d ON d.id = n.detailId
        JOIN Category c ON c.id = n.categoryId
        LEFT JOIN CategoryTranslation ct ON ct.categoryId = c.id
            AND ct.language = :language AND :language <> 'ko'
        LEFT JOIN NewsletterTranslation t ON t.newsletterId = n.id
            AND t.language = :language AND :language <> 'ko'
        LEFT JOIN Subscribe s ON s.newsletterId = n.id AND s.memberId = :memberId
        WHERE n.id = :newsletterId
    """)
    Optional<NewsletterWithDetailResponse> findNewsletterWithDetailById(
            @Param("newsletterId") Long newsletterId,
            @Param("memberId") Long memberId,
            @Param("language") String language
    );
}
