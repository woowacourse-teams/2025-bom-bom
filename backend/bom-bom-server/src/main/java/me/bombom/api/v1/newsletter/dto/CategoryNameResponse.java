package me.bombom.api.v1.newsletter.dto;

import jakarta.validation.constraints.NotNull;

public record CategoryNameResponse(
        @NotNull Long id,
        @NotNull String originalName,
        @NotNull String name
) {
}
