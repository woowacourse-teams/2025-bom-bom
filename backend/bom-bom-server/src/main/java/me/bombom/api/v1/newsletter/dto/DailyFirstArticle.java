package me.bombom.api.v1.newsletter.dto;

import java.time.LocalDate;

public record DailyFirstArticle(LocalDate arrivedDate, Long articleId) {
}
