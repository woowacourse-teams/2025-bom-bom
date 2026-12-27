package me.bombom.api.v1.newsletter.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_category_translation_category_language",
        columnNames = {"category_id", "language"}
))
public class CategoryTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long categoryId;

    @Column(nullable = false, length = 2)
    private String language;

    @Column(nullable = false)
    private String name;

    public static String displayName(String originalName, String translatedName) {
        if (translatedName == null || translatedName.isBlank()) {
            return originalName;
        }
        return translatedName.strip();
    }

    @Builder
    public CategoryTranslation(
            @NonNull Long categoryId,
            @NonNull String language,
            @NonNull String name
    ) {
        this.categoryId = categoryId;
        this.language = language;
        this.name = name;
    }
}
