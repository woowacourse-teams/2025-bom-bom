-- 회원당 구독 수(구독 깊이) 구간별로 얼마나 읽는지 (주 단위, 월요일 시작, KST).
-- 한 줄 = 한 주 × 구독 수 구간. "몇 개 구독할 때 가장 많이 읽나"를 본다.
--
-- 구독 수 정의: 현재 구독 표(core.subscribe)는 해지하면 행이 지워져 과거 주의 구독 수를 알 수 없다.
-- 그래서 "그 주 일요일까지 지난 28일 동안 메일을 보낸 서로 다른 뉴스레터 수"로 근사한다(newsletters_28d).
-- 지난 28일 메일이 0통인 회원은 빠진다(구독이 없거나 받은 메일이 없는 회원).
--
-- 칸
--   members                 그 주 구간에 속한 회원 수
--   median_weekly_reads     그 주 읽음 수 중앙값 (article_read_history 행 수 = 읽은 아티클 수)
--   avg_weekly_reads        그 주 읽음 수 평균
--   median_weekly_reads_of_readers  그 주 1번 이상 읽은 회원만의 읽음 수 중앙값 (대부분이 0이라 전체 중앙값은 0이 된다)
--   weekly_readers_rate     그 주 1번 이상 읽은 회원 비율
--   read_28d_rate           지난 28일(주 끝 기준) 안에 1번 이상 읽은 회원 비율
--   avg_reads_per_newsletter  회원당 주간 읽음 수 / 구독 수 평균
--
-- 한계
--   * 근사치라 메일을 드물게 보내는 뉴스레터(월간 등)는 28일 안에 안 오면 안 센다.
--   * 운영 DB에서 오래된 아티클이 지워져 2026-10 이전은 구독 수가 작게 나온다. 28일 창을 채우려고 2026-11-02 주부터 낸다.
--   * 탈퇴 회원은 core.member에서 빠져 제외된다. 진행 중인 이번 주는 뺀다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.subscription_depth` AS
WITH weeks AS (
  SELECT week_start, DATE_ADD(week_start, INTERVAL 6 DAY) AS week_end
  FROM UNNEST(GENERATE_DATE_ARRAY(
    DATE '2026-11-02',
    DATE_SUB(DATE_TRUNC(CURRENT_DATE('Asia/Seoul'), WEEK(MONDAY)), INTERVAL 7 DAY),
    INTERVAL 7 DAY
  )) AS week_start
),
depth AS (
  SELECT w.week_start, a.member_id, COUNT(DISTINCT a.newsletter_id) AS newsletters_28d
  FROM weeks w
  JOIN `bombom-analytics.core.article` a
    ON a.arrived_date_time >= DATETIME(DATE_SUB(w.week_end, INTERVAL 27 DAY))
   AND a.arrived_date_time < DATETIME(DATE_ADD(w.week_end, INTERVAL 1 DAY))
  JOIN `bombom-analytics.mart.member_base` m ON m.member_id = a.member_id
  GROUP BY 1, 2
),
reads AS (
  SELECT
    w.week_start,
    r.member_id,
    COUNTIF(DATE(r.read_at) >= w.week_start) AS weekly_reads,
    COUNT(*) AS reads_28d
  FROM weeks w
  JOIN `bombom-analytics.core.article_read_history` r
    ON r.read_at >= DATETIME(DATE_SUB(w.week_end, INTERVAL 27 DAY))
   AND r.read_at < DATETIME(DATE_ADD(w.week_end, INTERVAL 1 DAY))
  GROUP BY 1, 2
),
member_week AS (
  SELECT
    d.week_start,
    d.member_id,
    d.newsletters_28d,
    CASE
      WHEN d.newsletters_28d = 1 THEN 1
      WHEN d.newsletters_28d = 2 THEN 2
      WHEN d.newsletters_28d = 3 THEN 3
      WHEN d.newsletters_28d BETWEEN 4 AND 5 THEN 4
      WHEN d.newsletters_28d BETWEEN 6 AND 7 THEN 5
      WHEN d.newsletters_28d BETWEEN 8 AND 10 THEN 6
      WHEN d.newsletters_28d BETWEEN 11 AND 15 THEN 7
      ELSE 8
    END AS depth_bucket_order,
    CASE
      WHEN d.newsletters_28d = 1 THEN '1'
      WHEN d.newsletters_28d = 2 THEN '2'
      WHEN d.newsletters_28d = 3 THEN '3'
      WHEN d.newsletters_28d BETWEEN 4 AND 5 THEN '4-5'
      WHEN d.newsletters_28d BETWEEN 6 AND 7 THEN '6-7'
      WHEN d.newsletters_28d BETWEEN 8 AND 10 THEN '8-10'
      WHEN d.newsletters_28d BETWEEN 11 AND 15 THEN '11-15'
      ELSE '16+'
    END AS depth_bucket,
    IFNULL(r.weekly_reads, 0) AS weekly_reads,
    IFNULL(r.reads_28d, 0) AS reads_28d
  FROM depth d
  LEFT JOIN reads r USING (week_start, member_id)
)
SELECT
  week_start,
  depth_bucket_order,
  depth_bucket,
  COUNT(*) AS members,
  ROUND(AVG(newsletters_28d), 2) AS avg_newsletters,
  APPROX_QUANTILES(weekly_reads, 2)[OFFSET(1)] AS median_weekly_reads,
  ROUND(AVG(weekly_reads), 2) AS avg_weekly_reads,
  APPROX_QUANTILES(IF(weekly_reads > 0, weekly_reads, NULL), 2)[OFFSET(1)] AS median_weekly_reads_of_readers,
  SUM(weekly_reads) AS total_weekly_reads,
  COUNTIF(weekly_reads > 0) AS weekly_readers,
  ROUND(SAFE_DIVIDE(COUNTIF(weekly_reads > 0), COUNT(*)), 4) AS weekly_readers_rate,
  COUNTIF(reads_28d > 0) AS readers_28d,
  ROUND(SAFE_DIVIDE(COUNTIF(reads_28d > 0), COUNT(*)), 4) AS read_28d_rate,
  ROUND(AVG(weekly_reads / newsletters_28d), 3) AS avg_reads_per_newsletter
FROM member_week
GROUP BY 1, 2, 3
