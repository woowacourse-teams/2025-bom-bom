package me.bombom.api.v1.highlight.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.highlight.domain.Highlight;
import me.bombom.api.v1.highlight.domain.HighlightLocation;
import me.bombom.api.v1.highlight.dto.HighlightPreview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HighlightRepository extends JpaRepository<Highlight, Long>, CustomHighlightRepository {

    @Query(value = """
            SELECT article_id AS articleId, title, text, DATE(created_at) AS highlightedOn FROM (
                SELECT h.id, h.article_id, a.title, h.text, h.created_at,
                       ROW_NUMBER() OVER (PARTITION BY h.article_id ORDER BY h.created_at DESC, h.id DESC) AS rn
                FROM highlight h JOIN article a ON a.id = h.article_id AND a.member_id = h.member_id
                WHERE h.member_id = :memberId AND h.created_at >= :start AND h.created_at < :end
                  AND h.text REGEXP '[^[:space:]]'
            ) ranked WHERE rn = 1 ORDER BY created_at DESC, id DESC LIMIT :limit
            """, nativeQuery = true)
    List<HighlightPreview> findLatestHighlightsPerArticle(
            @Param("memberId") Long memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("limit") int limit
    );

    Optional<Highlight> findByArticleIdAndHighlightLocation(Long articleId, HighlightLocation highlightLocation);

    int countByMemberId(Long memberId);

    List<Highlight> findAllByArticleId(Long articleId);

    void deleteAllByMemberId(Long memberId);

    @Modifying(clearAutomatically = true)
    @Query("""
                UPDATE Highlight h 
                SET h.articleId = 0 
                WHERE h.articleId IN :articleIds
            """)
    void bulkUpdateArticleDeleted(List<Long> articleIds);
}
