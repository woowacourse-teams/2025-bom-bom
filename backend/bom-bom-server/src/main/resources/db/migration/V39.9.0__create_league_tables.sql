CREATE TABLE league_week
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    start_date DATE        NOT NULL,
    opened_at  DATETIME(6) NOT NULL,
    settled_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_league_week_start_date (start_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE league_group
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    week_id    BIGINT      NOT NULL,
    tier       VARCHAR(20) NOT NULL,
    group_no   INT         NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_league_group_week_tier_no (week_id, tier, group_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE league_member
(
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    week_id           BIGINT      NOT NULL,
    member_id         BIGINT      NOT NULL,
    group_id          BIGINT      NOT NULL,
    score             INT         NOT NULL DEFAULT 0,
    read_count        INT         NOT NULL DEFAULT 0,
    daily_read_counts CHAR(7)     NOT NULL DEFAULT '0000000',
    visit_mask        INT         NOT NULL DEFAULT 0,
    reached_at        DATETIME(6) NOT NULL,
    final_rank        INT         NULL,
    result            VARCHAR(20) NULL,
    result_checked_at DATETIME(6) NULL,
    created_at        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_league_member_week_member (week_id, member_id),
    INDEX idx_league_member_group (group_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE member_league
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    member_id  BIGINT      NOT NULL,
    tier       VARCHAR(20) NOT NULL,
    idle_weeks INT         NOT NULL DEFAULT 0,
    keep_weeks INT         NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_member_league_member (member_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
