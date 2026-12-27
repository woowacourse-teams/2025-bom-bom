package me.bombom.api.v1.member.dto;

import me.bombom.api.v1.newsletter.domain.CategoryTranslation;

public record CategoryReadCount(
        Long id,
        String originalName,
        String name,
        long count
) {

    public CategoryReadCount {
        name = CategoryTranslation.displayName(originalName, name);
    }
}
