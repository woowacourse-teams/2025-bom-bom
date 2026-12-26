CREATE TABLE newsletter_daily_receipt
(
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    arrived_date   DATE        NOT NULL,
    newsletter_id  BIGINT      NOT NULL,
    birth_year     INT         NOT NULL,
    received_count INT         NOT NULL,
    created_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_newsletter_daily_receipt_date_newsletter_year (arrived_date, newsletter_id, birth_year)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE newsletter_ranking
(
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    ranked_date   DATE        NOT NULL,
    sort_type     VARCHAR(20) NOT NULL,
    age_group     VARCHAR(20) NOT NULL,
    newsletter_id BIGINT      NOT NULL,
    rank_order    INT         NOT NULL,
    created_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_newsletter_ranking_date_sort_age_newsletter (ranked_date, sort_type, age_group, newsletter_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
