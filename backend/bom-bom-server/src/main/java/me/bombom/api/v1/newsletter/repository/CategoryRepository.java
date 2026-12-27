package me.bombom.api.v1.newsletter.repository;

import java.util.List;
import me.bombom.api.v1.newsletter.domain.Category;
import me.bombom.api.v1.newsletter.dto.CategoryNameResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("""
            SELECT new me.bombom.api.v1.newsletter.dto.CategoryNameResponse(
                c.id, c.name, coalesce(nullif(trim(ct.name), ''), c.name)
            )
            FROM Category c
            LEFT JOIN CategoryTranslation ct ON ct.categoryId = c.id
                AND ct.language = :language AND :language <> 'ko'
            ORDER BY c.id
            """)
    List<CategoryNameResponse> findCategoryNames(@Param("language") String language);
}
