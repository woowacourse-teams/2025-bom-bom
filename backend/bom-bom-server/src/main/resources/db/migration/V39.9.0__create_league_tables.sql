-- 주간 리그. 월요일 0시부터 일요일 24시까지를 한 주로 하고, 단계별로 20명씩 조를 짜 XP로 겨룬다.

-- 한 주가 한 행이다. start_date의 UNIQUE가 같은 주를 두 번 여는 것을 막는다.
CREATE TABLE league_week
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    start_date DATE        NOT NULL COMMENT '월요일',
    opened_at  DATETIME(6) NOT NULL COMMENT '조 편성을 마친 시각. 이 시각 전의 읽기는 편성하면서 한 번에 반영한다',
    settled_at DATETIME(6) NULL COMMENT '결과를 확정한 시각. 채워지면 XP를 더 받지 않는다',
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
    group_no   INT         NOT NULL COMMENT '단계 안의 조 번호(1부터)',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_league_group_week_tier_no (week_id, tier, group_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- 회원 한 명의 한 주 기록. 순위는 저장하지 않고 조회할 때 정렬하며, 마감할 때만 final_rank로 남긴다.
CREATE TABLE league_member
(
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    week_id           BIGINT      NOT NULL,
    member_id         BIGINT      NOT NULL,
    group_id          BIGINT      NOT NULL,
    score             INT         NOT NULL DEFAULT 0 COMMENT '이번 주 XP(꾸준함 보너스로 시작)',
    read_count        INT         NOT NULL DEFAULT 0 COMMENT '이번 주에 읽은 뉴스레터 수',
    daily_read_counts CHAR(7)     NOT NULL DEFAULT '0000000' COMMENT '월~일 하루 읽은 수. 3100000이면 월 3개, 화 1개(하루 최대 9까지만 적음)',
    visit_mask        INT         NOT NULL DEFAULT 0 COMMENT '접속한 요일 비트. 월=1, 화=2 … 일=64',
    reached_at        DATETIME(6) NOT NULL COMMENT '현재 XP에 도달한 시각. 동점이면 먼저 도달한 회원이 앞선다',
    final_rank        INT         NULL COMMENT '마감할 때 확정한 순위',
    result            VARCHAR(20) NULL COMMENT 'PROMOTED, STAYED, DEMOTED',
    result_checked_at DATETIME(6) NULL COMMENT '지난주 결과 화면을 확인한 시각',
    created_at        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_league_member_week_member (week_id, member_id),
    INDEX idx_league_member_group (group_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- 회원이 지금 속한 단계. 2주 연속 하나도 읽지 않으면 행을 지우고, 다시 읽으면 새싹에서 시작한다.
CREATE TABLE member_league
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    member_id  BIGINT      NOT NULL,
    tier       VARCHAR(20) NOT NULL,
    idle_weeks INT         NOT NULL DEFAULT 0 COMMENT '하나도 읽지 않고 연속으로 지나간 주 수',
    keep_weeks INT         NOT NULL DEFAULT 0 COMMENT '꾸준함. 주 3일 이상 읽기를 연속으로 이어 온 주 수',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_member_league_member (member_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
