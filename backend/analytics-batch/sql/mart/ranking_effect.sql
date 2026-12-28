-- 랭킹 탭(주간 리그) 도입 효과 비교 뷰 (주 단위, 월요일 시작, KST).
--
-- 뷰
--   mart.ranking_effect_period        날짜 기준표. 한 줄 = 하루. 아래 뷰는 모두 여기의 날짜만 쓴다
--   mart.ranking_effect_member        (재료) 회원 기준표. 한 줄 = 한 회원. 비교 집단 여부와 도입 전 습관
--   mart.ranking_effect_member_week   (재료) 한 줄 = 한 주 × 읽은 회원
--   mart.ranking_effect_weekly        한 줄 = 한 주. 전체 회원
--   mart.ranking_effect_daily         한 줄 = 하루. 전체 회원
--   mart.ranking_effect_same_members  한 줄 = 한 주. 2026-11-23 전에 가입한 같은 회원만
--   mart.ranking_effect_same_trend    한 줄 = 한 주. 같은 회원의 감소를 랭킹이 없던 때의 감소와 견준다
--   mart.ranking_effect_segment       한 줄 = 한 주 × 도입 전 읽기 습관
--   mart.ranking_effect_summary       한 줄 = 비교 대상 × 지표. 도입 전후 주평균
--
-- 공통 규칙
--   * 부하 테스트 계정(provider = loadtest)만 뺀다. 운영진은 BigQuery에 구분할 열이 없어 들어 있다.
--   * 탈퇴 회원의 읽기도 센다. 빼면 시간이 갈수록 지난 주 숫자가 줄고 다음 주 읽음 비율이 높게 나온다.
--     mart.member_base는 탈퇴 회원을 빼므로 그 위에 만든 뷰와는 숫자가 조금 다르다.
--   * 배치는 매일 01:00에 돌아 전날까지만 온전하다. 오늘 0~1시 읽기는 빼고, 적재된 날까지로 완료 여부를 정한다.
--   * 비율은 0~1이고 분자·분모 칸을 함께 둔다.
--   * 도착한 날 읽기 = DATE(도착 시각) = DATE(읽은 시각). 서버 LeagueRead.isArrivalDay와 같고,
--     글이 지워져 도착 시각을 모르면 도착한 날로 세지 않는다. 비율의 분모에서는 이런 읽기를 뺀다
--     (지워진 글이 9월 20%, 도입 전 4%라 분모에 두면 옛날 주가 실제보다 낮게 나온다).

-- ---------------------------------------------------------------------------
-- 날짜 기준표. 기준일을 바꿀 때는 params만 고친다.
--   period         참고(~11/22) / 도입 전(11/23~12/13) / 예고 주(12/14~12/20) / 도입 주(12/21~12/27) / 도입 후(12/28~)
--                  예고 화면이 떠 있던 주는 도입 전에도 도입 후에도 넣지 않는다. 도입 전 시작과 끝은 월요일과 일요일이어야 한다
--   ranking_stage  그날 끝 기준 랭킹 화면 상태: 공개 전 / 예고(12/14~) / 운영(12/26 23:22~)
--   week_has_holiday, week_weekday_holidays  그 주에 공휴일이 있는지, 월~금 공휴일이 며칠인지
--   is_loaded, week_is_completed             그날/그 주 일요일까지 읽음 이력이 적재됐는지
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_period` AS
WITH params AS (
  SELECT
    DATE '2026-09-07' AS first_week_start,
    DATE '2026-11-23' AS before_start_date,  -- 가입 추천이 같은 날 들어가 그 이전은 섞지 않는다
    DATE '2026-12-13' AS before_end_date,    -- 예고 화면이 열리기 전날
    DATE '2026-12-28' AS after_start_date,
    DATE '2026-12-14' AS preview_start_date,
    DATE '2026-12-21' AS launch_week_start_date,
    DATETIME '2026-12-26 23:22:00' AS launched_at
),
-- 2026년은 운영 DB의 holiday 테이블(V33.3.2)과 같다. 2027년은 그 테이블에 아직 없어 직접 적었다. 4월부터는 추가해야 한다.
holidays AS (
  SELECT * FROM UNNEST([
    STRUCT(DATE '2026-09-24' AS holiday_date, '추석 연휴' AS holiday_name),
    STRUCT(DATE '2026-09-25', '추석'),
    STRUCT(DATE '2026-09-26', '추석 연휴'),
    STRUCT(DATE '2026-10-03', '개천절'),
    STRUCT(DATE '2026-10-05', '개천절 대체공휴일'),
    STRUCT(DATE '2026-10-09', '한글날'),
    STRUCT(DATE '2026-12-25', '성탄절'),
    STRUCT(DATE '2027-01-01', '신정'),
    STRUCT(DATE '2027-02-06', '설날 연휴'),
    STRUCT(DATE '2027-02-07', '설날'),
    STRUCT(DATE '2027-02-08', '설날 연휴'),
    STRUCT(DATE '2027-02-09', '설날 대체공휴일'),
    STRUCT(DATE '2027-03-01', '삼일절')
  ])
),
loaded AS (
  SELECT DATE_SUB(DATE(MAX(_extracted_at), 'Asia/Seoul'), INTERVAL 1 DAY) AS loaded_through_date
  FROM `bombom-analytics.core.article_read_history`
),
days AS (
  SELECT stat_date, DATE_TRUNC(stat_date, WEEK(MONDAY)) AS week_start
  FROM params, UNNEST(GENERATE_DATE_ARRAY(
    first_week_start,
    DATE_ADD(DATE_TRUNC(CURRENT_DATE('Asia/Seoul'), WEEK(MONDAY)), INTERVAL 6 DAY)
  )) AS stat_date
)
SELECT
  d.stat_date,
  d.week_start,
  DATE_ADD(d.week_start, INTERVAL 6 DAY) AS week_end,
  CASE
    WHEN d.stat_date < p.before_start_date THEN 1
    WHEN d.stat_date <= p.before_end_date THEN 2
    WHEN d.stat_date < p.launch_week_start_date THEN 3
    WHEN d.stat_date < p.after_start_date THEN 4
    ELSE 5
  END AS period_order,
  CASE
    WHEN d.stat_date < p.before_start_date THEN '참고'
    WHEN d.stat_date <= p.before_end_date THEN '도입 전'
    WHEN d.stat_date < p.launch_week_start_date THEN '예고 주'
    WHEN d.stat_date < p.after_start_date THEN '도입 주'
    ELSE '도입 후'
  END AS period,
  CASE
    WHEN d.stat_date < p.preview_start_date THEN '공개 전'
    WHEN d.stat_date < DATE(p.launched_at) THEN '예고'
    ELSE '운영'
  END AS ranking_stage,
  h.holiday_date IS NOT NULL AS is_holiday,
  h.holiday_name,
  COUNT(h.holiday_date) OVER (PARTITION BY d.week_start) > 0 AS week_has_holiday,
  COUNTIF(h.holiday_date IS NOT NULL AND EXTRACT(DAYOFWEEK FROM d.stat_date) BETWEEN 2 AND 6)
    OVER (PARTITION BY d.week_start) AS week_weekday_holidays,
  d.stat_date <= l.loaded_through_date AS is_loaded,
  DATE_ADD(d.week_start, INTERVAL 6 DAY) <= l.loaded_through_date AS week_is_completed,
  p.before_start_date,
  p.before_end_date,
  p.after_start_date,
  p.preview_start_date,
  p.launch_week_start_date,
  p.launched_at
FROM days d
CROSS JOIN params p
CROSS JOIN loaded l
LEFT JOIN holidays h ON h.holiday_date = d.stat_date;

-- ---------------------------------------------------------------------------
-- 회원 기준표 (재료).
--   is_same_member    도입 전 기간이 시작되기 전에 가입했고 그때까지 탈퇴하지 않은 회원. 뒤에 탈퇴해도 남긴다
--   before_read_days  도입 전 3주 동안 읽은 날 수(0~21)
--   segment           그 값을 주당 읽은 날 수로 바꿔 나눈 습관(1일 미만, 1~3일 미만, 3일 이상). 한 번 정해지면 바뀌지 않는다.
--                     경계를 주 수에 곱해 구하므로 도입 전 길이가 바뀌어도 주당 뜻은 같다(3주면 3일과 9일)
-- 탈퇴 기록은 운영 DB에서 일정 기간 뒤 지워지므로 raw의 지난 전체본까지 본다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_member` AS
WITH base AS (
  SELECT
    before_start_date,
    before_end_date,
    launch_week_start_date,
    DIV(DATE_DIFF(before_end_date, before_start_date, DAY) + 1, 7) AS before_weeks
  FROM `bombom-analytics.mart.ranking_effect_period`
  LIMIT 1
),
members AS (
  SELECT id AS member_id, DATE(created_at) AS signup_date, CAST(NULL AS DATE) AS withdrawn_date
  FROM `bombom-analytics.core.member`
  WHERE provider != 'loadtest' AND created_at IS NOT NULL
  UNION ALL
  SELECT member_id, MIN(joined_date), MAX(deleted_date)
  FROM `bombom-analytics.raw.withdrawn_member`
  WHERE provider != 'loadtest'
    AND member_id NOT IN (SELECT id FROM `bombom-analytics.core.member`)
  GROUP BY member_id
),
before_reads AS (
  SELECT h.member_id, COUNT(DISTINCT DATE(h.read_at)) AS before_read_days
  FROM `bombom-analytics.core.article_read_history` h
  CROSS JOIN base b
  WHERE DATE(h.read_at) BETWEEN b.before_start_date AND b.before_end_date
  GROUP BY 1
),
flagged AS (
  SELECT
    m.member_id,
    m.signup_date,
    m.withdrawn_date,
    m.signup_date < b.before_start_date
      AND (m.withdrawn_date IS NULL OR m.withdrawn_date >= b.before_start_date) AS is_same_member,
    m.signup_date BETWEEN b.before_start_date AND b.before_end_date AS joined_in_before,
    m.signup_date > b.before_end_date AND m.signup_date < b.launch_week_start_date AS joined_in_preview,
    m.signup_date >= b.launch_week_start_date AS joined_after_preview,
    b.before_weeks,
    IFNULL(r.before_read_days, 0) AS before_read_days
  FROM members m
  CROSS JOIN base b
  LEFT JOIN before_reads r USING (member_id)
)
SELECT
  member_id,
  signup_date,
  withdrawn_date,
  is_same_member,
  before_read_days,
  CASE
    WHEN joined_in_before THEN 5
    WHEN joined_in_preview THEN 6
    WHEN joined_after_preview THEN 7
    WHEN NOT is_same_member THEN NULL
    WHEN before_read_days = 0 THEN 1
    WHEN before_read_days < 1 * before_weeks THEN 2
    WHEN before_read_days < 3 * before_weeks THEN 3
    ELSE 4
  END AS segment_order,
  CASE
    WHEN joined_in_before THEN '도입 전 3주에 가입'
    WHEN joined_in_preview THEN '예고 주에 가입'
    WHEN joined_after_preview THEN '도입 주부터 가입'
    WHEN NOT is_same_member THEN NULL
    WHEN before_read_days = 0 THEN '안 읽음'
    WHEN before_read_days < 1 * before_weeks THEN '가끔 (주 1일 미만)'
    WHEN before_read_days < 3 * before_weeks THEN '주 1~3일 미만'
    ELSE '주 3일 이상'
  END AS segment
FROM flagged;

-- ---------------------------------------------------------------------------
-- 주 × 읽은 회원 (재료). 그 주에 하나라도 읽은 회원만 나온다.
--   arrival_day_reads / article_missing_reads  도착한 날 읽은 수 / 글이 지워져 도착 시각을 모르는 수
--   days_1, days_2, days_3, days_4_plus        하루에 1개·2개·3개·4개 이상 읽은 날 수
--   prev_read_date                             이 주 전에 마지막으로 읽은 날. 없으면 이 주에 처음 읽은 것
--   read_next_week                             다음 주에도 읽었는지. 다음 주가 끝나지 않았으면 NULL
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_member_week` AS
WITH weeks AS (
  SELECT DISTINCT week_start, week_is_completed
  FROM `bombom-analytics.mart.ranking_effect_period`
),
member_day AS (
  SELECT
    h.member_id,
    DATE(h.read_at) AS read_date,
    COUNT(*) AS reads,
    COUNTIF(DATE(a.arrived_date_time) = DATE(h.read_at)) AS arrival_day_reads,
    COUNTIF(a.id IS NULL) AS article_missing_reads
  FROM `bombom-analytics.core.article_read_history` h
  LEFT JOIN `bombom-analytics.core.article` a ON a.id = h.article_id
  LEFT JOIN `bombom-analytics.core.member` m ON m.id = h.member_id
  WHERE IFNULL(m.provider, '') != 'loadtest'
  GROUP BY 1, 2
),
member_day_with_prev AS (
  SELECT *, LAG(read_date) OVER (PARTITION BY member_id ORDER BY read_date) AS prev_read_date
  FROM member_day
),
member_week AS (
  SELECT
    p.week_start,
    d.member_id,
    SUM(d.reads) AS reads,
    COUNT(*) AS read_days,
    SUM(d.arrival_day_reads) AS arrival_day_reads,
    SUM(d.article_missing_reads) AS article_missing_reads,
    COUNTIF(d.reads = 1) AS days_1,
    COUNTIF(d.reads = 2) AS days_2,
    COUNTIF(d.reads = 3) AS days_3,
    COUNTIF(d.reads >= 4) AS days_4_plus,
    MAX(d.reads) AS max_reads_in_day,
    MIN(d.read_date) AS first_read_date,
    ARRAY_AGG(d.prev_read_date ORDER BY d.read_date LIMIT 1)[OFFSET(0)] AS prev_read_date
  FROM member_day_with_prev d
  JOIN `bombom-analytics.mart.ranking_effect_period` p ON p.stat_date = d.read_date AND p.is_loaded
  GROUP BY 1, 2
)
SELECT
  w.*,
  w.prev_read_date IS NULL AS is_first_read,
  IFNULL(DATE_DIFF(w.first_read_date, w.prev_read_date, DAY) >= 30, FALSE) AS is_returned,
  IF(nw.week_is_completed, n.member_id IS NOT NULL, NULL) AS read_next_week
FROM member_week w
LEFT JOIN weeks nw ON nw.week_start = DATE_ADD(w.week_start, INTERVAL 7 DAY)
LEFT JOIN member_week n ON n.member_id = w.member_id AND n.week_start = DATE_ADD(w.week_start, INTERVAL 7 DAY);

-- ---------------------------------------------------------------------------
-- 주별 핵심 지표, 전체 회원.
--   is_completed              그 주 일요일까지 적재됐는지. 진행 중인 주는 FALSE이고 어제까지의 값이다
--   read_members, reads       읽은 회원 수, 읽은 수
--   reads_per_member_avg / _median, read_days_per_member_avg   읽은 회원 1인당
--   read3_* / read5_*         주 3일 / 5일 이상 읽은 회원 수와 읽은 회원 중 비율
--   arrival_day_rate          arrival_day_reads / arrival_known_reads
--   member_days               읽은 회원일(회원 × 읽은 날). member_days_N / member_days = 하루 N개 읽은 비율
--   next_week_rate            next_week_read_members / read_members. next_week_period가 다르면 기간을 넘는 값이다
--   returned_members          마지막으로 읽은 지 30일 이상 지나 다시 읽은 회원
--   first_read_members        처음 읽은 회원. 2026-06 이전 이력은 그때 남아 있던 글로만 채워 넣은 것이라,
--                             그 전에 읽고 글이 지워진 회원이 처음 읽은 것으로 잡힐 수 있다
--   max_reads_in_day          한 회원이 하루에 읽은 최댓값(급증 확인용)
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_weekly` AS
WITH weeks AS (
  SELECT DISTINCT week_start, week_end, period_order, period, week_has_holiday, week_weekday_holidays, week_is_completed
  FROM `bombom-analytics.mart.ranking_effect_period`
),
agg AS (
  SELECT
    week_start,
    COUNT(*) AS read_members,
    SUM(reads) AS reads,
    ARRAY_AGG(reads ORDER BY reads) AS sorted_reads,
    SUM(read_days) AS member_days,
    COUNTIF(read_days >= 3) AS read3_members,
    COUNTIF(read_days >= 5) AS read5_members,
    SUM(arrival_day_reads) AS arrival_day_reads,
    SUM(article_missing_reads) AS article_missing_reads,
    SUM(days_1) AS member_days_1,
    SUM(days_2) AS member_days_2,
    SUM(days_3) AS member_days_3,
    SUM(days_4_plus) AS member_days_4_plus,
    IF(LOGICAL_AND(read_next_week IS NOT NULL), COUNTIF(read_next_week), NULL) AS next_week_read_members,
    COUNTIF(is_returned) AS returned_members,
    COUNTIF(is_first_read) AS first_read_members,
    MAX(max_reads_in_day) AS max_reads_in_day
  FROM `bombom-analytics.mart.ranking_effect_member_week`
  GROUP BY 1
)
SELECT
  w.week_start,
  w.week_end,
  w.period_order,
  w.period,
  w.week_has_holiday,
  w.week_weekday_holidays,
  w.week_is_completed AS is_completed,
  IFNULL(a.read_members, 0) AS read_members,
  IFNULL(a.reads, 0) AS reads,
  ROUND(SAFE_DIVIDE(a.reads, a.read_members), 2) AS reads_per_member_avg,
  (a.sorted_reads[SAFE_OFFSET(DIV(a.read_members - 1, 2))] + a.sorted_reads[SAFE_OFFSET(DIV(a.read_members, 2))]) / 2
    AS reads_per_member_median,
  a.member_days,
  ROUND(SAFE_DIVIDE(a.member_days, a.read_members), 2) AS read_days_per_member_avg,
  a.read3_members,
  ROUND(SAFE_DIVIDE(a.read3_members, a.read_members), 4) AS read3_rate,
  a.read5_members,
  ROUND(SAFE_DIVIDE(a.read5_members, a.read_members), 4) AS read5_rate,
  a.arrival_day_reads,
  a.reads - a.article_missing_reads AS arrival_known_reads,
  a.article_missing_reads,
  ROUND(SAFE_DIVIDE(a.arrival_day_reads, a.reads - a.article_missing_reads), 4) AS arrival_day_rate,
  a.member_days_1,
  a.member_days_2,
  a.member_days_3,
  a.member_days_4_plus,
  ROUND(SAFE_DIVIDE(a.member_days_1, a.member_days), 4) AS member_days_1_rate,
  ROUND(SAFE_DIVIDE(a.member_days_2, a.member_days), 4) AS member_days_2_rate,
  ROUND(SAFE_DIVIDE(a.member_days_3, a.member_days), 4) AS member_days_3_rate,
  ROUND(SAFE_DIVIDE(a.member_days_4_plus, a.member_days), 4) AS member_days_4_plus_rate,
  a.next_week_read_members,
  ROUND(SAFE_DIVIDE(a.next_week_read_members, a.read_members), 4) AS next_week_rate,
  n.period AS next_week_period,
  a.returned_members,
  a.first_read_members,
  a.max_reads_in_day
FROM weeks w
LEFT JOIN agg a USING (week_start)
LEFT JOIN weeks n ON n.week_start = DATE_ADD(w.week_start, INTERVAL 7 DAY);

-- ---------------------------------------------------------------------------
-- 날짜별 지표, 전체 회원. 요일 차이가 커서(주말은 평일의 1/3) 같은 요일끼리 비교한다.
--   weekday_order  월 = 1 … 일 = 7
-- 적재가 끝난 날만 나온다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_daily` AS
WITH reads AS (
  SELECT DATE(h.read_at) AS stat_date, COUNT(DISTINCT h.member_id) AS read_members, COUNT(*) AS reads
  FROM `bombom-analytics.core.article_read_history` h
  LEFT JOIN `bombom-analytics.core.member` m ON m.id = h.member_id
  WHERE IFNULL(m.provider, '') != 'loadtest'
  GROUP BY 1
)
SELECT
  p.stat_date,
  p.week_start,
  MOD(EXTRACT(DAYOFWEEK FROM p.stat_date) + 5, 7) + 1 AS weekday_order,
  ['일', '월', '화', '수', '목', '금', '토'][ORDINAL(EXTRACT(DAYOFWEEK FROM p.stat_date))] AS weekday,
  p.period_order,
  p.period,
  p.ranking_stage,
  p.is_holiday,
  p.holiday_name,
  p.week_has_holiday,
  IFNULL(r.read_members, 0) AS read_members,
  IFNULL(r.reads, 0) AS reads,
  ROUND(SAFE_DIVIDE(r.reads, r.read_members), 2) AS reads_per_member_avg
FROM `bombom-analytics.mart.ranking_effect_period` p
LEFT JOIN reads r USING (stat_date)
WHERE p.is_loaded;

-- ---------------------------------------------------------------------------
-- 같은 회원만 본 주별 지표. 새로 가입한 회원이 늘거나 줄어도 흔들리지 않는다.
--   members       비교 집단 중 그 주까지 가입한 회원 수. 도입 전부터는 고정이고, 참고 기간에는 아직 가입 전인 회원이 빠진다
--   read_rate     read_members / members
--   *_member_rate 비교 집단 전체를 분모로 한 비율. 읽은 회원만 분모로 한 비율은 읽는 사람이 줄면 오히려 오를 수 있다
-- 새 회원이 들어오지 않으므로 리그가 없어도 시간이 갈수록 준다. 랭킹 공개 전에도 줄고 있었다.
-- 도입 후 변화는 0이 아니라 아래 ranking_effect_same_trend의 평소 감소와 견준다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_same_members` AS
WITH weeks AS (
  SELECT DISTINCT week_start, week_end, period_order, period, week_has_holiday, week_weekday_holidays, week_is_completed
  FROM `bombom-analytics.mart.ranking_effect_period`
),
cohort AS (
  SELECT member_id, signup_date
  FROM `bombom-analytics.mart.ranking_effect_member`
  WHERE is_same_member
),
sizes AS (
  SELECT w.week_start, COUNT(*) AS members
  FROM weeks w JOIN cohort c ON c.signup_date <= w.week_end
  GROUP BY 1
),
agg AS (
  SELECT
    mw.week_start,
    COUNT(*) AS read_members,
    SUM(mw.reads) AS reads,
    ARRAY_AGG(mw.reads ORDER BY mw.reads) AS sorted_reads,
    SUM(mw.read_days) AS member_days,
    COUNTIF(mw.read_days >= 3) AS read3_members,
    COUNTIF(mw.read_days >= 5) AS read5_members,
    SUM(mw.arrival_day_reads) AS arrival_day_reads,
    SUM(mw.article_missing_reads) AS article_missing_reads,
    IF(LOGICAL_AND(mw.read_next_week IS NOT NULL), COUNTIF(mw.read_next_week), NULL) AS next_week_read_members,
    COUNTIF(mw.is_returned) AS returned_members
  FROM `bombom-analytics.mart.ranking_effect_member_week` mw
  JOIN cohort USING (member_id)
  GROUP BY 1
)
SELECT
  w.week_start,
  w.week_end,
  w.period_order,
  w.period,
  w.week_has_holiday,
  w.week_weekday_holidays,
  w.week_is_completed AS is_completed,
  s.members,
  IFNULL(a.read_members, 0) AS read_members,
  ROUND(SAFE_DIVIDE(IFNULL(a.read_members, 0), s.members), 4) AS read_rate,
  IFNULL(a.reads, 0) AS reads,
  ROUND(SAFE_DIVIDE(a.reads, a.read_members), 2) AS reads_per_member_avg,
  (a.sorted_reads[SAFE_OFFSET(DIV(a.read_members - 1, 2))] + a.sorted_reads[SAFE_OFFSET(DIV(a.read_members, 2))]) / 2
    AS reads_per_member_median,
  a.member_days,
  ROUND(SAFE_DIVIDE(a.member_days, a.read_members), 2) AS read_days_per_member_avg,
  a.read3_members,
  ROUND(SAFE_DIVIDE(a.read3_members, a.read_members), 4) AS read3_rate,
  ROUND(SAFE_DIVIDE(a.read3_members, s.members), 4) AS read3_member_rate,
  a.read5_members,
  ROUND(SAFE_DIVIDE(a.read5_members, a.read_members), 4) AS read5_rate,
  ROUND(SAFE_DIVIDE(a.read5_members, s.members), 4) AS read5_member_rate,
  a.arrival_day_reads,
  a.reads - a.article_missing_reads AS arrival_known_reads,
  ROUND(SAFE_DIVIDE(a.arrival_day_reads, a.reads - a.article_missing_reads), 4) AS arrival_day_rate,
  a.next_week_read_members,
  ROUND(SAFE_DIVIDE(a.next_week_read_members, a.read_members), 4) AS next_week_rate,
  n.period AS next_week_period,
  a.returned_members
FROM weeks w
LEFT JOIN sizes s USING (week_start)
LEFT JOIN agg a USING (week_start)
LEFT JOIN weeks n ON n.week_start = DATE_ADD(w.week_start, INTERVAL 7 DAY);

-- ---------------------------------------------------------------------------
-- 같은 회원의 감소가 평소와 다른지 본다. 도입 전부터 끝난 주만 나온다.
-- 방법: 랭킹이 없던 때에도 같은 방식(기준 월요일 전에 가입한 회원, 첫 3주 평균 = 100)으로 묶음을 만들어
--       같은 주차에 몇이 남았는지 견준다. 기준 월요일은 2026-09-07부터 한 주씩 옮긴다.
--   weeks_since_start      도입 전 시작 주 = 0
--   prev_week_change_rate  읽은 회원 수의 전주 대비 변화율(%)
--   read_index             읽은 회원 수 / 도입 전 주평균 × 100
--   usual_index            앞선 묶음들의 같은 주차 평균. 예고 화면이 열리기 전 주만 쓴다. _min, _max는 묶음별 최소와 최대
--   usual_groups           평균에 들어간 묶음 수. 주차가 갈수록 줄고 0이 되면 usual_* 칸은 NULL이다
--   usual_read_members     평소처럼 줄었다면 나왔을 읽은 회원 수 = 도입 전 주평균 × usual_index / 100
--   index_gap              read_index - usual_index. 음수면 평소보다 더 줄었다
-- 읽는 법: 도입 후의 index_gap을 0이 아니라 공개 전인 예고 주의 값과 견준다. 예고 주에 이미 벌어진 격차는 랭킹 탓이 아니다.
--         도입 주는 일요일 하루만 공개된 주라 거의 공개 전 값이다.
-- 도입 전 3주로 그은 직선을 늘려 쓰지 않는 이유: 과거 묶음에 대 보니 3점으로 정한 기울기가 크게 흔들려 몇 주만 지나도 빗나갔다.
-- 한계: 앞선 묶음끼리 회원과 달력이 많이 겹쳐 서로 독립이 아니다. 연말처럼 과거 묶음에 없던 계절 변화는 걸러 내지 못한다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_same_trend` AS
WITH base AS (
  SELECT
    before_start_date,
    preview_start_date,
    DIV(DATE_DIFF(before_end_date, before_start_date, DAY) + 1, 7) AS before_weeks
  FROM `bombom-analytics.mart.ranking_effect_period`
  LIMIT 1
),
weeks AS (
  SELECT DISTINCT week_start, week_end, period_order, period, week_has_holiday
  FROM `bombom-analytics.mart.ranking_effect_period`
  WHERE week_is_completed
),
-- 기준 월요일마다 한 묶음. 마지막 묶음(before_start_date)이 도입 전후를 비교하는 같은 회원이다
group_week AS (
  SELECT
    g.week_start AS group_start,
    w.week_start,
    DIV(DATE_DIFF(w.week_start, g.week_start, DAY), 7) AS weeks_since_start,
    COUNT(*) AS read_members
  FROM weeks g
  JOIN base b ON g.week_start <= b.before_start_date
  JOIN `bombom-analytics.mart.ranking_effect_member` m
    ON m.signup_date < g.week_start AND (m.withdrawn_date IS NULL OR m.withdrawn_date >= g.week_start)
  JOIN `bombom-analytics.mart.ranking_effect_member_week` mw ON mw.member_id = m.member_id
  JOIN weeks w ON w.week_start = mw.week_start AND w.week_start >= g.week_start
  GROUP BY 1, 2, 3
),
group_base AS (
  SELECT g.group_start, SUM(g.read_members) / ANY_VALUE(b.before_weeks) AS base_read_members
  FROM group_week g
  JOIN base b ON g.weeks_since_start < b.before_weeks
  GROUP BY 1
),
indexed AS (
  SELECT g.*, a.base_read_members, 100 * SAFE_DIVIDE(g.read_members, a.base_read_members) AS read_index
  FROM group_week g
  JOIN group_base a USING (group_start)
),
usual AS (
  SELECT
    i.weeks_since_start,
    AVG(i.read_index) AS usual_index,
    MIN(i.read_index) AS usual_index_min,
    MAX(i.read_index) AS usual_index_max,
    COUNT(*) AS usual_groups
  FROM indexed i
  CROSS JOIN base b
  WHERE i.group_start < b.before_start_date
    AND i.week_start < b.preview_start_date
    -- 첫 3주가 모두 예고 전이어야 기준값이 섞이지 않는다
    AND DATE_ADD(i.group_start, INTERVAL 7 * b.before_weeks DAY) <= b.preview_start_date
  GROUP BY 1
)
SELECT
  i.week_start,
  w.week_end,
  w.period_order,
  w.period,
  w.week_has_holiday,
  i.weeks_since_start,
  i.read_members,
  ROUND(100 * SAFE_DIVIDE(
    i.read_members - LAG(i.read_members) OVER (ORDER BY i.week_start),
    LAG(i.read_members) OVER (ORDER BY i.week_start)), 1) AS prev_week_change_rate,
  ROUND(i.read_index, 1) AS read_index,
  ROUND(u.usual_index, 1) AS usual_index,
  ROUND(u.usual_index_min, 1) AS usual_index_min,
  ROUND(u.usual_index_max, 1) AS usual_index_max,
  IFNULL(u.usual_groups, 0) AS usual_groups,
  ROUND(i.base_read_members * u.usual_index / 100, 1) AS usual_read_members,
  ROUND(i.read_index - u.usual_index, 1) AS index_gap
FROM indexed i
JOIN base b ON i.group_start = b.before_start_date
JOIN weeks w ON w.week_start = i.week_start
LEFT JOIN usual u USING (weeks_since_start);

-- ---------------------------------------------------------------------------
-- 도입 전 읽기 습관별 주별 활동. 누가 바뀌었는지 본다.
--   segment   1 안 읽음(0일) / 2 가끔(3주에 1~2일) / 3 주 1~3일 미만(3~8일) / 4 주 3일 이상(9일 이상)
--             5 도입 전 3주에 가입 / 6 예고 주에 가입 / 7 도입 주부터 가입 (3주를 다 관찰하지 못해 따로 둔다)
--   members   그 주까지 가입한 회원 수. 1~4는 도입 전부터 고정이다
--   비율과 1인당 값의 분모는 읽은 회원이 아니라 members다(read_days_per_reader_avg만 읽은 회원)
-- 읽는 법: 도입 전 숫자로 나눴으므로 리그가 없어도 "주 3일 이상"은 내려가고 "안 읽음"은 올라간다(평균으로의 회귀).
--         리그가 없던 11/2~11/22로 같은 분류를 해도 다음 3주에 같은 방향으로 움직였다.
--         도입 전후 차이를 그대로 효과로 읽지 말고 구간 사이 차이와 도입 후 주끼리의 흐름으로 본다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_segment` AS
WITH weeks AS (
  SELECT DISTINCT week_start, week_end, period_order, period, week_has_holiday, week_is_completed
  FROM `bombom-analytics.mart.ranking_effect_period`
),
sizes AS (
  SELECT w.week_start, m.segment_order, m.segment, COUNT(*) AS members
  FROM weeks w
  JOIN `bombom-analytics.mart.ranking_effect_member` m
    ON m.segment_order IS NOT NULL AND m.signup_date <= w.week_end
  GROUP BY 1, 2, 3
),
agg AS (
  SELECT
    mw.week_start,
    m.segment_order,
    COUNT(*) AS read_members,
    SUM(mw.reads) AS reads,
    SUM(mw.read_days) AS member_days,
    COUNTIF(mw.read_days >= 3) AS read3_members,
    COUNTIF(mw.read_days >= 5) AS read5_members
  FROM `bombom-analytics.mart.ranking_effect_member_week` mw
  JOIN `bombom-analytics.mart.ranking_effect_member` m USING (member_id)
  GROUP BY 1, 2
)
SELECT
  w.week_start,
  w.week_end,
  w.period_order,
  w.period,
  w.week_has_holiday,
  w.week_is_completed AS is_completed,
  s.segment_order,
  s.segment,
  s.members,
  IFNULL(a.read_members, 0) AS read_members,
  ROUND(SAFE_DIVIDE(IFNULL(a.read_members, 0), s.members), 4) AS read_rate,
  IFNULL(a.reads, 0) AS reads,
  ROUND(SAFE_DIVIDE(IFNULL(a.reads, 0), s.members), 2) AS reads_per_member_avg,
  IFNULL(a.member_days, 0) AS member_days,
  ROUND(SAFE_DIVIDE(a.member_days, a.read_members), 2) AS read_days_per_reader_avg,
  IFNULL(a.read3_members, 0) AS read3_members,
  ROUND(SAFE_DIVIDE(IFNULL(a.read3_members, 0), s.members), 4) AS read3_rate,
  IFNULL(a.read5_members, 0) AS read5_members,
  ROUND(SAFE_DIVIDE(IFNULL(a.read5_members, 0), s.members), 4) AS read5_rate
FROM sizes s
JOIN weeks w USING (week_start)
LEFT JOIN agg a USING (week_start, segment_order);

-- ---------------------------------------------------------------------------
-- 도입 전후 요약. 끝난 주만 쓰고, 주별 값을 한 주에 한 표씩 평균 낸다.
--   scope                 전체 회원 / 같은 회원(11/23 전 가입). Looker 표에는 이 칸으로 필터를 건다
--   before_avg, after_avg 도입 전·후 주평균. 비율은 % 단위(0~100)
--   change_rate           (after - before) / before × 100. 단위가 %인 지표는 change_diff(%p 차이)로 읽는 편이 낫다
--   before_weeks, after_weeks  평균에 들어간 끝난 주 수
--   after_avg_no_holiday, after_weeks_no_holiday  공휴일이 있는 주를 뺀 도입 후 값. 도입 전 3주에는 공휴일이 없다
--   usual_after_avg, usual_change_rate  같은 회원의 읽은 회원 수에만 있다. 랭킹이 없던 때처럼 줄었다면 나왔을 도입 후 주평균과 변화율.
--                         change_rate는 0이 아니라 이 값과 견준다. 주별 흐름은 ranking_effect_same_trend로 본다
-- "다음 주에도 읽은 비율"은 두 주가 모두 같은 기간일 때만 쓴다. 12/7 주는 다음 주가 예고 주라 빠져 도입 전이 2주다.
-- 도입 후 끝난 주가 없으면 도입 후와 변화 칸은 NULL이다.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_effect_summary` AS
WITH long AS (
  SELECT '전체 회원' AS scope, 1 AS scope_order, w.period, w.week_has_holiday, x.*
  FROM `bombom-analytics.mart.ranking_effect_weekly` w,
  UNNEST([
    STRUCT(1 AS sort_order, '읽은 회원 수' AS metric, '명' AS unit, CAST(w.read_members AS FLOAT64) AS value),
    STRUCT(2, '읽은 수', '건', CAST(w.reads AS FLOAT64)),
    STRUCT(3, '1인당 읽은 수 (평균)', '건', SAFE_DIVIDE(w.reads, w.read_members)),
    STRUCT(4, '1인당 읽은 수 (중앙값)', '건', w.reads_per_member_median),
    STRUCT(5, '1인당 읽은 날 수', '일', SAFE_DIVIDE(w.member_days, w.read_members)),
    STRUCT(6, '주 3일 이상 읽은 회원 수', '명', CAST(w.read3_members AS FLOAT64)),
    STRUCT(7, '주 3일 이상 읽은 비율', '%', 100 * SAFE_DIVIDE(w.read3_members, w.read_members)),
    STRUCT(8, '주 5일 이상 읽은 회원 수', '명', CAST(w.read5_members AS FLOAT64)),
    STRUCT(9, '주 5일 이상 읽은 비율', '%', 100 * SAFE_DIVIDE(w.read5_members, w.read_members)),
    STRUCT(10, '도착한 날 읽은 비율', '%', 100 * SAFE_DIVIDE(w.arrival_day_reads, w.arrival_known_reads)),
    STRUCT(11, '하루 1개 읽은 회원일 비율', '%', 100 * SAFE_DIVIDE(w.member_days_1, w.member_days)),
    STRUCT(12, '하루 2개 읽은 회원일 비율', '%', 100 * SAFE_DIVIDE(w.member_days_2, w.member_days)),
    STRUCT(13, '하루 3개 읽은 회원일 비율', '%', 100 * SAFE_DIVIDE(w.member_days_3, w.member_days)),
    STRUCT(14, '하루 4개 이상 읽은 회원일 비율', '%', 100 * SAFE_DIVIDE(w.member_days_4_plus, w.member_days)),
    STRUCT(15, '다음 주에도 읽은 비율', '%',
      IF(w.next_week_period = w.period, 100 * SAFE_DIVIDE(w.next_week_read_members, w.read_members), NULL)),
    STRUCT(16, '30일 이상 쉬다 돌아온 회원 수', '명', CAST(w.returned_members AS FLOAT64)),
    STRUCT(17, '처음 읽은 회원 수', '명', CAST(w.first_read_members AS FLOAT64))
  ]) AS x
  WHERE w.is_completed AND w.period IN ('도입 전', '도입 후')
  UNION ALL
  SELECT '같은 회원', 2, s.period, s.week_has_holiday, x.*
  FROM `bombom-analytics.mart.ranking_effect_same_members` s,
  UNNEST([
    STRUCT(1 AS sort_order, '읽은 회원 수' AS metric, '명' AS unit, CAST(s.read_members AS FLOAT64) AS value),
    STRUCT(2, '읽은 수', '건', CAST(s.reads AS FLOAT64)),
    STRUCT(3, '1인당 읽은 수 (평균)', '건', SAFE_DIVIDE(s.reads, s.read_members)),
    STRUCT(4, '1인당 읽은 수 (중앙값)', '건', s.reads_per_member_median),
    STRUCT(5, '1인당 읽은 날 수', '일', SAFE_DIVIDE(s.member_days, s.read_members)),
    STRUCT(6, '주 3일 이상 읽은 회원 수', '명', CAST(s.read3_members AS FLOAT64)),
    STRUCT(7, '주 3일 이상 읽은 비율', '%', 100 * SAFE_DIVIDE(s.read3_members, s.read_members)),
    STRUCT(8, '주 5일 이상 읽은 회원 수', '명', CAST(s.read5_members AS FLOAT64)),
    STRUCT(9, '주 5일 이상 읽은 비율', '%', 100 * SAFE_DIVIDE(s.read5_members, s.read_members)),
    STRUCT(10, '도착한 날 읽은 비율', '%', 100 * SAFE_DIVIDE(s.arrival_day_reads, s.arrival_known_reads)),
    STRUCT(15, '다음 주에도 읽은 비율', '%',
      IF(s.next_week_period = s.period, 100 * SAFE_DIVIDE(s.next_week_read_members, s.read_members), NULL)),
    STRUCT(16, '30일 이상 쉬다 돌아온 회원 수', '명', CAST(s.returned_members AS FLOAT64))
  ]) AS x
  WHERE s.is_completed AND s.period IN ('도입 전', '도입 후')
),
agg AS (
  SELECT
    scope_order, scope, sort_order, metric, unit,
    AVG(IF(period = '도입 전', value, NULL)) AS before_avg,
    AVG(IF(period = '도입 후', value, NULL)) AS after_avg,
    COUNTIF(period = '도입 전' AND value IS NOT NULL) AS before_weeks,
    COUNTIF(period = '도입 후' AND value IS NOT NULL) AS after_weeks,
    AVG(IF(period = '도입 후' AND NOT week_has_holiday, value, NULL)) AS after_avg_no_holiday,
    COUNTIF(period = '도입 후' AND NOT week_has_holiday AND value IS NOT NULL) AS after_weeks_no_holiday
  FROM long
  GROUP BY 1, 2, 3, 4, 5
),
-- 견줄 묶음이 없는 주가 하나라도 끼면 도입 후 평균과 대상 주가 달라지므로 비운다
usual AS (
  SELECT IF(COUNTIF(usual_read_members IS NULL) = 0, AVG(usual_read_members), NULL) AS usual_after_avg
  FROM `bombom-analytics.mart.ranking_effect_same_trend`
  WHERE period = '도입 후'
)
SELECT
  scope_order,
  scope,
  sort_order,
  metric,
  unit,
  ROUND(before_avg, 2) AS before_avg,
  ROUND(after_avg, 2) AS after_avg,
  ROUND(after_avg - before_avg, 2) AS change_diff,
  ROUND(100 * SAFE_DIVIDE(after_avg - before_avg, before_avg), 1) AS change_rate,
  before_weeks,
  after_weeks,
  ROUND(after_avg_no_holiday, 2) AS after_avg_no_holiday,
  after_weeks_no_holiday,
  ROUND(u.usual_after_avg, 2) AS usual_after_avg,
  ROUND(100 * SAFE_DIVIDE(u.usual_after_avg - before_avg, before_avg), 1) AS usual_change_rate
FROM agg
LEFT JOIN usual u ON agg.scope = '같은 회원' AND agg.metric = '읽은 회원 수';
