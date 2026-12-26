-- 독서왕 순위가 어제보다 몇 계단 오르내렸는지 보여 주려고 하루를 마친 순위를 남긴다. 어제와 오늘 치만 둔다.
CREATE TABLE daily_reading_rank
(
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    ranking_type VARCHAR(20) NOT NULL COMMENT 'MONTHLY, CONTINUE, ROOKIE',
    ranked_date  DATE        NOT NULL COMMENT '이 순위로 하루를 마친 날',
    member_id    BIGINT      NOT NULL,
    rank_order   BIGINT      NOT NULL,
    created_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_daily_reading_rank_type_date_member (ranking_type, ranked_date, member_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
