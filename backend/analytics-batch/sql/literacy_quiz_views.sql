-- 제1회 봄봄 문해력 평가 분석 뷰.
-- 적용 순서: 서버 배포 → Lambda TABLES에 literacy_quiz_attempt 추가 → 배치가 core.literacy_quiz_attempt를 만든 뒤 실행한다.
-- GA4 내보내기(analytics_509165076)는 매일 테이블(events_YYYYMMDD)이라 하루 늦게 들어온다.
-- DB 뷰는 운영자가 숨긴 기록(hidden = 1)을 뺀다. 시도 시각 열(started_at 등)은 KST다.
-- 시간: GA4 event_timestamp는 UTC 마이크로초라 KST로 바꿔 쓴다. DB 시각 열의 시간대는 첫 적재 뒤 실측으로 확인한다.

-- 1. GA4 퀴즈 이벤트를 한 줄씩 편 기준표.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_ga4_events` AS
SELECT
  DATE(TIMESTAMP_MICROS(event_timestamp), 'Asia/Seoul') AS event_date_kst,
  DATETIME(TIMESTAMP_MICROS(event_timestamp), 'Asia/Seoul') AS event_at_kst,
  event_name,
  user_pseudo_id,
  user_id,
  (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'attempt_code') AS attempt_code,
  (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'platform') AS platform,
  (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'entry') AS entry,
  (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'invited_by_code') AS invited_by_code,
  (SELECT COALESCE(value.int_value, SAFE_CAST(value.string_value AS INT64)) FROM UNNEST(event_params) WHERE key = 'correct_count') AS correct_count,
  (SELECT COALESCE(value.int_value, SAFE_CAST(value.string_value AS INT64)) FROM UNNEST(event_params) WHERE key = 'newsletter_id') AS newsletter_id,
  (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'page_location') AS page_location,
  collected_traffic_source.manual_source AS utm_source,
  collected_traffic_source.manual_medium AS utm_medium,
  collected_traffic_source.manual_campaign_name AS utm_campaign,
  session_traffic_source_last_click.manual_campaign.source AS session_source,
  session_traffic_source_last_click.manual_campaign.medium AS session_medium,
  traffic_source.source AS first_user_source,
  traffic_source.medium AS first_user_medium,
  device.category AS device_category
FROM `bombom-analytics.analytics_509165076.events_*`
WHERE _TABLE_SUFFIX >= '20261128'
  AND (
    event_name LIKE 'literacy_quiz_%'
    OR (event_name = 'page_view'
        AND REGEXP_CONTAINS((SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'page_location'), r'/literacy([/?#]|$)'))
  );

-- 2. 날짜별 깔때기(GA4, 사람 수 기준). 들어옴 → 시작 → 제출 → 랭킹 등록 → 도전장 → 뉴스레터 클릭.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_daily_funnel` AS
SELECT
  event_date_kst,
  COUNT(DISTINCT IF(event_name IN ('page_view', 'literacy_quiz_view'), user_pseudo_id, NULL)) AS visitors,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_view' AND entry = 'challenge', user_pseudo_id, NULL)) AS challenge_visitors,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_start', user_pseudo_id, NULL)) AS starters,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_submit', user_pseudo_id, NULL)) AS submitters,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_nickname_register', user_pseudo_id, NULL)) AS ranked_registrants,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_challenge_share', user_pseudo_id, NULL)) AS sharers,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_review_open', user_pseudo_id, NULL)) AS reviewers,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_newsletter_click', user_pseudo_id, NULL)) AS newsletter_clickers,
  COUNT(DISTINCT IF(event_name = 'literacy_quiz_browse_click', user_pseudo_id, NULL)) AS browse_clickers
FROM `bombom-analytics.mart.literacy_quiz_ga4_events`
GROUP BY 1;

-- 3. 유입 경로별(GA4). 처음 퀴즈를 본 이벤트의 경로로 사람을 한 번만 센다.
--    utm이 없으면 세션 경로, 그것도 없으면 첫 방문 경로를 쓴다. 도전장 링크는 utm_source=literacy_challenge.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_inflow` AS
WITH first_touch AS (
  SELECT user_pseudo_id,
    ARRAY_AGG(STRUCT(
      event_date_kst,
      COALESCE(utm_source, session_source, first_user_source, '(direct)') AS source,
      COALESCE(utm_medium, session_medium, first_user_medium, '(none)') AS medium,
      platform, device_category
    ) ORDER BY event_at_kst LIMIT 1)[OFFSET(0)] AS touch
  FROM `bombom-analytics.mart.literacy_quiz_ga4_events`
  WHERE event_name IN ('page_view', 'literacy_quiz_view')
  GROUP BY 1
),
progress AS (
  SELECT user_pseudo_id,
    LOGICAL_OR(event_name = 'literacy_quiz_start') AS started,
    LOGICAL_OR(event_name = 'literacy_quiz_submit') AS submitted,
    LOGICAL_OR(event_name = 'literacy_quiz_challenge_share') AS shared
  FROM `bombom-analytics.mart.literacy_quiz_ga4_events`
  GROUP BY 1
)
SELECT
  touch.event_date_kst AS first_visit_date,
  touch.source, touch.medium, touch.platform, touch.device_category,
  COUNT(*) AS visitors,
  COUNTIF(started) AS starters,
  COUNTIF(submitted) AS submitters,
  COUNTIF(shared) AS sharers,
  ROUND(SAFE_DIVIDE(COUNTIF(submitted), COUNT(*)), 4) AS submit_rate
FROM first_touch
JOIN progress USING (user_pseudo_id)
GROUP BY 1, 2, 3, 4, 5;

-- 4. 퀴즈로 확보한 회원(GA4 기준). 퀴즈를 처음 본 뒤 같은 브라우저에서 sign_up 이벤트가 난 사람.
--    로그인 기존 회원이 퀴즈만 푼 경우는 sign_up이 없어서 빠진다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_ga4_signups` AS
WITH quiz_first AS (
  SELECT user_pseudo_id, MIN(event_at_kst) AS first_quiz_at
  FROM `bombom-analytics.mart.literacy_quiz_ga4_events`
  GROUP BY 1
),
signups AS (
  SELECT user_pseudo_id,
    MIN(DATETIME(TIMESTAMP_MICROS(event_timestamp), 'Asia/Seoul')) AS signup_at,
    ANY_VALUE(user_id) AS user_id
  FROM `bombom-analytics.analytics_509165076.events_*`
  WHERE _TABLE_SUFFIX >= '20261128' AND event_name = 'sign_up'
  GROUP BY 1
)
SELECT DATE(s.signup_at) AS signup_date,
  q.user_pseudo_id, s.user_id, q.first_quiz_at, s.signup_at,
  DATETIME_DIFF(s.signup_at, q.first_quiz_at, MINUTE) AS minutes_to_signup
FROM quiz_first q
JOIN signups s USING (user_pseudo_id)
WHERE s.signup_at >= q.first_quiz_at;

-- 5. DB 기준 날짜별 시도(GA4 차단·광고 차단에 영향받지 않는 숫자).
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_attempt_daily` AS
SELECT
  DATE(started_at) AS started_date,
  platform,
  COUNT(*) AS attempts,
  COUNT(DISTINCT visitor_id) AS visitors,
  COUNTIF(ranked = 1) AS first_attempts,
  COUNTIF(submitted_at IS NOT NULL) AS submitted,
  COUNTIF(ranked = 1 AND submitted_at IS NOT NULL) AS first_attempts_submitted,
  COUNTIF(nickname_registered_at IS NOT NULL) AS nickname_registered,
  COUNTIF(invited_by_code IS NOT NULL) AS invited_attempts,
  COUNTIF(member_id IS NOT NULL) AS member_attempts,
  ROUND(AVG(IF(submitted_at IS NOT NULL, correct_count, NULL)), 2) AS avg_correct,
  ROUND(AVG(IF(submitted_at IS NOT NULL, elapsed_seconds, NULL)), 0) AS avg_elapsed_seconds
FROM `bombom-analytics.core.literacy_quiz_attempt`
WHERE hidden = 0
GROUP BY 1, 2;

-- 6. 도전장 확산(DB). 제출한 첫 시도마다 그 코드로 들어와 시작·제출한 사람 수.
--    k_factor = 초대받아 제출한 수 / 제출한 첫 시도 수. 1을 넘으면 스스로 퍼진다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_viral` AS
WITH base AS (
  SELECT attempt_code, DATE(submitted_at) AS submitted_date
  FROM `bombom-analytics.core.literacy_quiz_attempt`
  WHERE ranked = 1 AND hidden = 0 AND submitted_at IS NOT NULL
),
invited AS (
  SELECT invited_by_code AS attempt_code,
    COUNT(*) AS invited_starts,
    COUNTIF(submitted_at IS NOT NULL) AS invited_submits
  FROM `bombom-analytics.core.literacy_quiz_attempt`
  WHERE invited_by_code IS NOT NULL AND ranked = 1 AND hidden = 0
  GROUP BY 1
)
SELECT b.submitted_date,
  COUNT(*) AS submitted_first_attempts,
  COUNTIF(IFNULL(i.invited_starts, 0) > 0) AS inviters_with_visits,
  SUM(IFNULL(i.invited_starts, 0)) AS invited_starts,
  SUM(IFNULL(i.invited_submits, 0)) AS invited_submits,
  ROUND(SAFE_DIVIDE(SUM(IFNULL(i.invited_submits, 0)), COUNT(*)), 3) AS k_factor
FROM base b
LEFT JOIN invited i USING (attempt_code)
GROUP BY 1;

-- 7. 퀴즈로 확보한 회원(DB 기준). 로그인 뒤 claim으로 시도에 회원 번호가 붙은 경우만 센다.
--    acquired = 첫 시도가 가입보다 먼저인 회원, existing_member_played = 이미 회원이던 사람.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_member_acquisition` AS
WITH first_attempt AS (
  SELECT member_id, MIN(started_at) AS first_started_at,
    ANY_VALUE(invited_by_code IS NOT NULL) AS came_by_challenge
  FROM `bombom-analytics.core.literacy_quiz_attempt`
  WHERE member_id IS NOT NULL AND hidden = 0
  GROUP BY 1
)
SELECT f.member_id,
  m.signup_date,
  f.first_started_at,
  m.signup_source,
  m.signup_date >= DATE(f.first_started_at) AS acquired,
  f.came_by_challenge
FROM first_attempt f
JOIN `bombom-analytics.mart.member_base` m USING (member_id);

-- 8. 문항별 정답률(DB). answers 형식 "1|1,3|3|2|4" (문항 순서대로, 빈 칸은 안 풂).
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_question_accuracy` AS
WITH answer_key AS (
  SELECT * FROM UNNEST([
    STRUCT(1 AS question_number, '1' AS answer_key),
    STRUCT(2, '1,3'), STRUCT(3, '3'), STRUCT(4, '2'), STRUCT(5, '4')
  ])
),
picked AS (
  SELECT a.attempt_code, offset + 1 AS question_number, picked_value
  FROM `bombom-analytics.core.literacy_quiz_attempt` a,
    UNNEST(SPLIT(a.answers, '|')) AS picked_value WITH OFFSET
  WHERE a.ranked = 1 AND a.hidden = 0 AND a.submitted_at IS NOT NULL
)
SELECT p.question_number,
  COUNT(*) AS answered_attempts,
  COUNTIF(p.picked_value = k.answer_key) AS correct,
  COUNTIF(p.picked_value = '') AS unanswered,
  ROUND(COUNTIF(p.picked_value = k.answer_key) / COUNT(*), 4) AS correct_rate,
  APPROX_TOP_COUNT(IF(p.picked_value != k.answer_key, p.picked_value, NULL), 3) AS top_wrong_answers
FROM picked p
JOIN answer_key k USING (question_number)
GROUP BY 1;
