-- 일요일 저녁, 오늘 하나만 읽으면 강등을 피하는 회원에게 보낼 푸시. 푸시 서버가 PENDING 행을 읽어 보낸다.
CREATE TABLE league_demotion_notification
(
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    week_id       BIGINT        NOT NULL,
    member_id     BIGINT        NOT NULL,
    tier          VARCHAR(20)   NOT NULL COMMENT '지키려는 단계',
    status        VARCHAR(20)   NOT NULL,
    attempts      INT           NOT NULL DEFAULT 0,
    next_retry_at DATETIME(6)   NULL,
    last_error    VARCHAR(1024) NULL,
    created_at    DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_league_demotion_notification_week_member (week_id, member_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
