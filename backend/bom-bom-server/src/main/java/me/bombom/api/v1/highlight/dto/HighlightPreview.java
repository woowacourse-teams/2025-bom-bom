package me.bombom.api.v1.highlight.dto;

import java.sql.Date;

public record HighlightPreview(long articleId, String title, String text, Date highlightedOn) {
}
