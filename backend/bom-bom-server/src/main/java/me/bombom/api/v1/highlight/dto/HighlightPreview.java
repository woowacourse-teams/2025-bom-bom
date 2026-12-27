package me.bombom.api.v1.highlight.dto;

import java.time.LocalDate;

public interface HighlightPreview {
    long getArticleId();
    String getTitle();
    String getText();
    LocalDate getHighlightedOn();
}
