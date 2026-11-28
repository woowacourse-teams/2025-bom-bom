-- 제1회 봄봄 문해력 평가 도전 기록. 로그인 없이 시작하므로 visitor_id로 사람을 구분하고 member_id는 로그인했을 때만 채운다.
-- started_at, submitted_at, nickname_registered_at은 서버 Clock(Asia/Seoul) 기준 KST 시각이다.
CREATE TABLE literacy_quiz_attempt
(
    id                     BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_code           VARCHAR(8)  NOT NULL,
    visitor_id             VARCHAR(64) NOT NULL,
    member_id              BIGINT      NULL,
    invited_by_code        VARCHAR(8)  NULL,
    entry_source           VARCHAR(50) NULL,
    platform               VARCHAR(10) NOT NULL,
    ranked                 BOOLEAN     NOT NULL,
    hidden                 BOOLEAN     NOT NULL DEFAULT FALSE,
    started_at             DATETIME(6) NOT NULL,
    submitted_at           DATETIME(6) NULL,
    correct_count          INT         NULL,
    elapsed_seconds        INT         NULL,
    answers                VARCHAR(50) NULL,
    nickname               VARCHAR(20) NULL,
    nickname_registered_at DATETIME(6) NULL,
    created_at             DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at             DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_literacy_quiz_attempt_attempt_code UNIQUE (attempt_code)
);

-- hidden: 운영자가 조작이 의심되는 기록을 SQL로 TRUE로 바꾸면 순위·참여자 수·랭킹에서 빠진다.
-- 랭킹: 숨기지 않은 순위 대상(ranked)끼리 맞힌 개수 내림차순, 걸린 시간 오름차순, 먼저 제출한 순
CREATE INDEX idx_literacy_quiz_attempt_ranking
    ON literacy_quiz_attempt (ranked, hidden, correct_count DESC, elapsed_seconds, submitted_at);

-- 첫 시도 판별과 claim
CREATE INDEX idx_literacy_quiz_attempt_visitor_id ON literacy_quiz_attempt (visitor_id);

-- 첫 시도 판별과 탈퇴 정리
CREATE INDEX idx_literacy_quiz_attempt_member_id ON literacy_quiz_attempt (member_id);
