-- 주간 리그 뷰.
--
-- 아직 만들지 않았다. 리그 테이블 5개가 core에 들어온 뒤 실행한다.
--   1. sql/grants/analytics_ro_pending_grants.sql 구역 1 실행
--   2. 배치 Lambda 배포 + TABLES에 league_week,league_group,league_member,member_league,league_demotion_notification 추가
--   3. 다음 01:00 적재 뒤 이 파일 실행
--   core.league_demotion_notification은 원본이 0행이면 만들어지지 않는다(배치 규칙). 첫 푸시 대상이 생기기 전이면
--   mart.league_demotion_push만 실패하므로 나중에 다시 실행한다.
--
-- 리그 규칙 (서버 me.bombom.api.v1.league)
--   * 월요일 0시 20초에 지난주를 마감(settled_at)하고 새 주를 연다. 순위·결과는 마감할 때만 채워진다.
--   * 상·하위 25%가 승급·강등. 하나도 읽지 않으면 승급 구역이어도 유지, 새싹은 강등이 없고 다이아몬드는 승급이 없다.
--   * 2주 연속 하나도 읽지 않으면 리그에서 빠진다. 다시 읽으면 새싹으로 들어온다.
--   * 첫 주(2026-12-21)는 12/27에 열면서 최근 4주에 읽은 회원을 단계에 나눠 넣고 그 주 읽기를 소급했다.
--     화면은 12/26 23:22부터 보였으므로 첫 주 결과는 리그를 보고 읽은 결과가 아니다.
--   * 단계 VIBRANIUM은 AURORA(오로라)의 옛 이름이다. 서버 LeagueTier가 둘을 같은 단계로 읽으므로 여기서도 AURORA로 합친다.
--
-- 한계
--   * 탈퇴하면 league_member 행이 지워진다. 지난 주의 참가자 수가 나중에 조금 줄고 유지율은 조금 높게 나온다.
--     탈퇴 전 상태가 필요하면 raw.league_member의 실행별 전체본을 본다.
--   * 점수에는 접속(하루 3)과 꾸준함 보너스(최대 50)가 들어 있어 읽지 않은 회원도 0이 아닐 수 있다.

-- ---------------------------------------------------------------------------
-- 주 × 단계. 단계는 그 주에 속해 겨룬 단계(마감 뒤 옮겨 간 단계가 아니다).
--   members, read_members, zero_read_members   참가자, 하나라도 읽은 참가자, 읽은 수가 0인 참가자
--   score_avg, score_median                    주 XP
--   promoted, stayed, demoted                  마감 전이면 NULL
--   result_shown_members, result_checked_members, result_check_rate
--       결과 화면을 볼 수 있던 회원과 본 회원. 리그에서 빠지는 회원은 서버가 마감 시각으로 자동 확인 처리하므로 둘 다에서 뺀다
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.league_weekly` AS
WITH effect_weeks AS (
  SELECT DISTINCT week_start, period, week_has_holiday
  FROM `bombom-analytics.mart.ranking_effect_period`
),
participants AS (
  SELECT
    w.start_date AS week_start,
    w.settled_at,
    g.id AS group_id,
    IF(g.tier = 'VIBRANIUM', 'AURORA', g.tier) AS tier,
    m.score,
    m.read_count,
    LENGTH(REPLACE(m.daily_read_counts, '0', '')) AS read_days,
    m.result,
    m.result_checked_at,
    m.result IS NOT NULL AND IFNULL(m.result_checked_at != w.settled_at, TRUE) AS result_shown
  FROM `bombom-analytics.core.league_member` m
  JOIN `bombom-analytics.core.league_week` w ON w.id = m.week_id
  JOIN `bombom-analytics.core.league_group` g ON g.id = m.group_id
),
agg AS (
  SELECT
    week_start,
    tier,
    MAX(settled_at) IS NOT NULL AS is_settled,
    COUNT(DISTINCT group_id) AS group_count,
    COUNT(*) AS members,
    COUNTIF(read_count > 0) AS read_members,
    COUNTIF(read_count = 0) AS zero_read_members,
    AVG(score) AS score_avg,
    ARRAY_AGG(score ORDER BY score) AS sorted_scores,
    AVG(IF(read_count > 0, read_days, NULL)) AS read_days_per_reader_avg,
    COUNTIF(result = 'PROMOTED') AS promoted,
    COUNTIF(result = 'STAYED') AS stayed,
    COUNTIF(result = 'DEMOTED') AS demoted,
    COUNTIF(result_shown) AS result_shown_members,
    COUNTIF(result_shown AND result_checked_at IS NOT NULL) AS result_checked_members
  FROM participants
  GROUP BY 1, 2
)
SELECT
  a.week_start,
  e.period,
  e.week_has_holiday,
  a.is_settled,
  t.tier_order,
  a.tier,
  t.tier_name,
  a.group_count,
  a.members,
  a.read_members,
  ROUND(SAFE_DIVIDE(a.read_members, a.members), 4) AS read_rate,
  a.zero_read_members,
  ROUND(a.score_avg, 1) AS score_avg,
  (a.sorted_scores[OFFSET(DIV(a.members - 1, 2))] + a.sorted_scores[OFFSET(DIV(a.members, 2))]) / 2 AS score_median,
  ROUND(a.read_days_per_reader_avg, 2) AS read_days_per_reader_avg,
  IF(a.is_settled, a.promoted, NULL) AS promoted,
  IF(a.is_settled, a.stayed, NULL) AS stayed,
  IF(a.is_settled, a.demoted, NULL) AS demoted,
  IF(a.is_settled, a.result_shown_members, NULL) AS result_shown_members,
  IF(a.is_settled, a.result_checked_members, NULL) AS result_checked_members,
  IF(a.is_settled, ROUND(SAFE_DIVIDE(a.result_checked_members, a.result_shown_members), 4), NULL) AS result_check_rate
FROM agg a
JOIN UNNEST([
  STRUCT(1 AS tier_order, 'SPROUT' AS tier, '새싹' AS tier_name),
  STRUCT(2, 'SILVER', '실버'),
  STRUCT(3, 'GOLD', '골드'),
  STRUCT(4, 'PLATINUM', '플래티넘'),
  STRUCT(5, 'EMERALD', '에메랄드'),
  STRUCT(6, 'RUBY', '루비'),
  STRUCT(7, 'AURORA', '오로라'),
  STRUCT(8, 'DIAMOND', '다이아몬드')
]) AS t ON t.tier = a.tier
LEFT JOIN effect_weeks e USING (week_start);

-- ---------------------------------------------------------------------------
-- 이번 주 결과별 다음 주 읽음. 한 줄 = 한 주 × 결과. 다음 주까지 마감된 주만 나온다.
--   members                  그 결과를 받은 참가자
--   read_members             그중 이번 주에 읽은 회원
--   next_week_read_members   그중 다음 주에도 읽은 회원. next_week_rate = next_week_read_members / read_members
--   zero_read_members, zero_read_next_week_members   이번 주에 읽지 않은 회원과 그중 다음 주에 읽은 회원
-- 다음 주 읽음은 읽음 이력으로 본다. 리그에서 빠졌거나 다시 들어온 회원도 같은 기준으로 센다.
-- 승급한 회원은 원래 많이 읽는 회원이라 결과별 차이가 곧 결과의 효과는 아니다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.league_retention` AS
WITH weeks AS (
  SELECT id AS week_id, start_date AS week_start
  FROM `bombom-analytics.core.league_week`
  WHERE settled_at IS NOT NULL
),
reads AS (
  SELECT DISTINCT member_id, DATE_TRUNC(DATE(read_at), WEEK(MONDAY)) AS week_start
  FROM `bombom-analytics.core.article_read_history`
)
SELECT
  w.week_start,
  CASE m.result WHEN 'PROMOTED' THEN 1 WHEN 'STAYED' THEN 2 ELSE 3 END AS result_order,
  CASE m.result WHEN 'PROMOTED' THEN '승급' WHEN 'STAYED' THEN '유지' ELSE '강등' END AS result_name,
  COUNT(*) AS members,
  COUNTIF(m.read_count > 0) AS read_members,
  COUNTIF(m.read_count > 0 AND r.member_id IS NOT NULL) AS next_week_read_members,
  ROUND(SAFE_DIVIDE(COUNTIF(m.read_count > 0 AND r.member_id IS NOT NULL), COUNTIF(m.read_count > 0)), 4) AS next_week_rate,
  COUNTIF(m.read_count = 0) AS zero_read_members,
  COUNTIF(m.read_count = 0 AND r.member_id IS NOT NULL) AS zero_read_next_week_members
FROM `bombom-analytics.core.league_member` m
JOIN weeks w USING (week_id)
JOIN weeks n ON n.week_start = DATE_ADD(w.week_start, INTERVAL 7 DAY)
LEFT JOIN reads r ON r.member_id = m.member_id AND r.week_start = n.week_start
WHERE m.result IS NOT NULL
GROUP BY 1, 2, 3;

-- ---------------------------------------------------------------------------
-- 참여 주차별 유지율. 한 줄 = 리그에 처음 들어온 주 × 그 뒤 몇 주째. 마감된 주만 나온다.
--   weeks_since_join  0 = 처음 들어온 주
--   members           그 주에 처음 들어온 회원(고정), read_members = 그중 해당 주에 읽은 회원
-- 첫 주(2026-12-21)에 들어온 회원은 배치로 들어온 기존 회원이라 0주차에도 100%가 아니다. 그 뒤 주는 읽어야 들어온다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.league_cohort_retention` AS
WITH weeks AS (
  SELECT id AS week_id, start_date AS week_start
  FROM `bombom-analytics.core.league_week`
  WHERE settled_at IS NOT NULL
),
joined AS (
  SELECT m.member_id, MIN(w.week_start) AS join_week
  FROM `bombom-analytics.core.league_member` m
  JOIN weeks w USING (week_id)
  GROUP BY 1
),
reads AS (
  SELECT DISTINCT member_id, DATE_TRUNC(DATE(read_at), WEEK(MONDAY)) AS week_start
  FROM `bombom-analytics.core.article_read_history`
)
SELECT
  j.join_week,
  DIV(DATE_DIFF(w.week_start, j.join_week, DAY), 7) AS weeks_since_join,
  w.week_start,
  COUNT(*) AS members,
  COUNT(r.member_id) AS read_members,
  ROUND(COUNT(r.member_id) / COUNT(*), 4) AS read_rate
FROM joined j
JOIN weeks w ON w.week_start >= j.join_week
LEFT JOIN reads r ON r.member_id = j.member_id AND r.week_start = w.week_start
GROUP BY 1, 2, 3;

-- ---------------------------------------------------------------------------
-- 일요일 강등 방지 푸시. 한 줄 = 한 주.
--   서버가 일요일 18:57에 "지금은 강등 구역이지만 오늘 하나만 읽으면 벗어나는" 회원을 고르고 19:00에 보낸다.
--   대상은 그때까지 일요일에 읽지 않은 회원이므로, 19:00 뒤에 읽었으면 푸시 뒤에 읽은 것이다.
--   targets                    대상 수
--   sent, skipped, failed, pending  기기 하나라도 성공 / 알림을 꺼 둠 / 실패(FAILED·DEAD, 기기 없음 포함) / 보내지 못하고 지나감
--   sent_read_members, sent_read_rate        받은 회원 중 일요일 19시 뒤에 읽은 회원
--   sent_avoided_members, sent_avoided_rate  받은 회원 중 강등되지 않은 회원 (마감 전이면 NULL)
--   not_sent_*                 받지 못한 대상. 비교용이지만 알림을 끄거나 앱이 없는 회원이라 성향이 다르고 수가 적다
-- 푸시를 보고 읽었는지(알림 열기)는 이 테이블로 알 수 없다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.league_demotion_push` AS
WITH targets AS (
  SELECT
    w.start_date AS week_start,
    DATE_ADD(w.start_date, INTERVAL 6 DAY) AS push_date,
    w.settled_at IS NOT NULL AS is_settled,
    n.member_id,
    n.status,
    n.status = 'SENT' AS is_sent,
    IFNULL(m.result != 'DEMOTED', FALSE) AS avoided
  FROM `bombom-analytics.core.league_demotion_notification` n
  JOIN `bombom-analytics.core.league_week` w ON w.id = n.week_id
  LEFT JOIN `bombom-analytics.core.league_member` m ON m.week_id = n.week_id AND m.member_id = n.member_id
),
evening_reads AS (
  SELECT DISTINCT member_id, DATE(read_at) AS read_date
  FROM `bombom-analytics.core.article_read_history`
  WHERE EXTRACT(HOUR FROM read_at) >= 19
),
agg AS (
  SELECT
    t.week_start,
    t.push_date,
    t.is_settled,
    COUNT(*) AS targets,
    COUNTIF(t.is_sent) AS sent,
    COUNTIF(t.status = 'SKIPPED') AS skipped,
    COUNTIF(t.status IN ('FAILED', 'DEAD')) AS failed,
    COUNTIF(t.status = 'PENDING') AS pending,
    COUNTIF(t.is_sent AND r.member_id IS NOT NULL) AS sent_read_members,
    COUNTIF(t.is_sent AND t.avoided) AS sent_avoided_members,
    COUNTIF(NOT t.is_sent) AS not_sent,
    COUNTIF(NOT t.is_sent AND r.member_id IS NOT NULL) AS not_sent_read_members,
    COUNTIF(NOT t.is_sent AND t.avoided) AS not_sent_avoided_members
  FROM targets t
  LEFT JOIN evening_reads r ON r.member_id = t.member_id AND r.read_date = t.push_date
  GROUP BY 1, 2, 3
)
SELECT
  week_start,
  push_date,
  is_settled,
  targets,
  sent,
  skipped,
  failed,
  pending,
  sent_read_members,
  ROUND(SAFE_DIVIDE(sent_read_members, sent), 4) AS sent_read_rate,
  IF(is_settled, sent_avoided_members, NULL) AS sent_avoided_members,
  IF(is_settled, ROUND(SAFE_DIVIDE(sent_avoided_members, sent), 4), NULL) AS sent_avoided_rate,
  not_sent,
  not_sent_read_members,
  ROUND(SAFE_DIVIDE(not_sent_read_members, not_sent), 4) AS not_sent_read_rate,
  IF(is_settled, not_sent_avoided_members, NULL) AS not_sent_avoided_members,
  IF(is_settled, ROUND(SAFE_DIVIDE(not_sent_avoided_members, not_sent), 4), NULL) AS not_sent_avoided_rate
FROM agg;
