-- 뉴스레터마다 하루에 배달된 글 수. 글은 회원이 지우거나 보관 한도를 넘으면 사라지므로, 열독률의 분모로 쓰려고 그날그날 세어 둔다.
CREATE TABLE newsletter_daily_receipt
(
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    arrived_date   DATE        NOT NULL COMMENT '글이 도착한 날',
    newsletter_id  BIGINT      NOT NULL,
    birth_year     INT         NOT NULL COMMENT '받은 회원의 출생 연도. 생년월일을 등록하지 않았으면 0',
    received_count INT         NOT NULL,
    created_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_newsletter_daily_receipt_date_newsletter_year (arrived_date, newsletter_id, birth_year)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- 하루에 한 번 다시 매기는 뉴스레터 순위. 어제보다 몇 계단 오르내렸는지 보여 주려고 바로 앞 순위까지만 둔다.
CREATE TABLE newsletter_ranking
(
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    ranked_date   DATE        NOT NULL COMMENT '순위를 매긴 날',
    sort_type     VARCHAR(20) NOT NULL COMMENT 'SUBSCRIBER_COUNT(구독자 수), READ_RATE(열독률)',
    age_group     VARCHAR(20) NOT NULL COMMENT 'ALL, AGE10S, AGE20S, AGE30S, AGE40S, AGE50PLUS',
    newsletter_id BIGINT      NOT NULL,
    rank_order    INT         NOT NULL,
    created_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_newsletter_ranking_date_sort_age_newsletter (ranked_date, sort_type, age_group, newsletter_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
