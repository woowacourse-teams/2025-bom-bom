-- 문해력 평가 핵심 지표 (날짜별, KST): 평가 → 가입 전환율, 바이럴 계수.
-- 기존 뷰는 고치지 않고 그 위에서 비율만 낸다.
--   mart.literacy_quiz_summary  날짜별 방문·시작·제출·퀴즈 후 가입 "수"는 있지만 전환율이 없고, 분모에 기존 회원이 섞인다.
--   mart.literacy_quiz_viral    제출자당 초대 제출 수(k_factor)는 있지만 초대 "시작자" 기준 계수가 없다.
--
-- 칸 (가입 전환: GA4 기반, mart.literacy_quiz_participant, 날짜 = 처음 퀴즈 이벤트를 본 날)
--   quiz_starters          퀴즈를 시작한 브라우저 수 (user_pseudo_id)
--   existing_member_starters  그중 퀴즈 전에 이미 회원이던 수
--   prospect_starters      starters - 기존 회원 = 가입할 수 있었던 참여자
--   signups_after_quiz     퀴즈 뒤에 같은 브라우저로 가입한 수
--   signup_conversion_rate signups_after_quiz / prospect_starters
-- 칸 (바이럴: DB 기반, core.literacy_quiz_attempt, 날짜 = 초대한 사람이 제출한 날)
--   submitters             첫 시도(ranked = 1)를 제출한 수
--   invited_new_starters   그날 제출된 시도의 초대 코드로 들어와 첫 시도(ranked = 1)를 시작한 수
--   invited_new_submitters 그중 제출까지 한 수
--   viral_k_starts         invited_new_starters / submitters  (제출자 1명이 데려온 신규 시작자)
--   viral_k_submits        invited_new_submitters / submitters
--   기존 literacy_quiz_viral은 초대한 시도도 첫 시도(ranked = 1)여야 세서, 재도전 뒤 공유한 초대를 놓친다
--   (11/29 실측: 초대 시작 3건이 0으로 나옴). 이 뷰는 초대한 시도의 종류를 가리지 않는다.
--
-- 한계
--   * 가입 전환은 GA4 웹 이벤트에서 같은 브라우저가 로그인해야 잡힌다. 다른 기기·앱에서 가입하면 빠진다.
--     GA4는 하루 늦게 들어오고, 앱(WebView) 이벤트엔 user_id가 없다.
--   * 운영자가 숨긴 시도(hidden = 1)는 뺀다. 11/28 출시 전 시험 시도(ranked = 0)는 첫 시도가 아니라 빠진다.
--   * 초대 계수는 초대받은 사람이 나중에 시작해도 초대한 사람의 제출일에 붙어서, 최근 날짜 값은 며칠 동안 오른다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.literacy_quiz_kpi` AS
WITH conversion AS (
  SELECT
    DATE(first_quiz_at) AS date,
    COUNTIF(started) AS quiz_starters,
    COUNTIF(started AND member_status = '기존 회원') AS existing_member_starters,
    COUNTIF(started AND member_status != '기존 회원') AS prospect_starters,
    COUNTIF(started AND member_status IN ('퀴즈 후 가입', '회원 (가입일 아직 미적재)')) AS signups_after_quiz
  FROM `bombom-analytics.mart.literacy_quiz_participant`
  GROUP BY 1
),
submitters AS (
  SELECT DATE(submitted_at) AS date, COUNT(*) AS submitters
  FROM `bombom-analytics.core.literacy_quiz_attempt`
  WHERE ranked = 1 AND hidden = 0 AND submitted_at IS NOT NULL
  GROUP BY 1
),
invited AS (
  -- 초대한 시도가 재도전(ranked = 0)이어도 센다. 날짜는 초대한 시도의 제출일(없으면 시작일).
  SELECT
    DATE(COALESCE(inviter.submitted_at, inviter.started_at)) AS date,
    COUNT(*) AS invited_new_starters,
    COUNTIF(a.submitted_at IS NOT NULL) AS invited_new_submitters
  FROM `bombom-analytics.core.literacy_quiz_attempt` a
  JOIN `bombom-analytics.core.literacy_quiz_attempt` inviter ON inviter.attempt_code = a.invited_by_code
  WHERE a.ranked = 1 AND a.hidden = 0 AND inviter.hidden = 0
  GROUP BY 1
),
viral AS (
  SELECT
    date,
    IFNULL(s.submitters, 0) AS submitters,
    IFNULL(i.invited_new_starters, 0) AS invited_new_starters,
    IFNULL(i.invited_new_submitters, 0) AS invited_new_submitters
  FROM submitters s
  FULL JOIN invited i USING (date)
)
SELECT
  date,
  IFNULL(c.quiz_starters, 0) AS quiz_starters,
  IFNULL(c.existing_member_starters, 0) AS existing_member_starters,
  IFNULL(c.prospect_starters, 0) AS prospect_starters,
  IFNULL(c.signups_after_quiz, 0) AS signups_after_quiz,
  ROUND(SAFE_DIVIDE(c.signups_after_quiz, c.prospect_starters), 4) AS signup_conversion_rate,
  IFNULL(v.submitters, 0) AS submitters,
  IFNULL(v.invited_new_starters, 0) AS invited_new_starters,
  IFNULL(v.invited_new_submitters, 0) AS invited_new_submitters,
  ROUND(SAFE_DIVIDE(v.invited_new_starters, v.submitters), 4) AS viral_k_starts,
  ROUND(SAFE_DIVIDE(v.invited_new_submitters, v.submitters), 4) AS viral_k_submits
FROM conversion c
FULL JOIN viral v USING (date)
