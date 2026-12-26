CREATE TABLE daily_reading_rank
(
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    ranking_type VARCHAR(20) NOT NULL,
    ranked_date  DATE        NOT NULL,
    member_id    BIGINT      NOT NULL,
    rank_order   BIGINT      NOT NULL,
    created_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_daily_reading_rank_type_date_member (ranking_type, ranked_date, member_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
