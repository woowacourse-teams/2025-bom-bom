package me.bombom.api.v1.newsletter.dto;

import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.newsletter.domain.CategoryTranslation;

public record CategoryNameResponse(
        @NotNull Long id,
        @NotNull String originalName,
        @NotNull String name
) {

    public CategoryNameResponse {
        name = CategoryTranslation.displayName(originalName, name);
    }
}
