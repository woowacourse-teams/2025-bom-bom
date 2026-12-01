-- 회원별 받은편지함 소화율 (주 단위, 월요일 시작, KST).
-- 한 줄 = 한 주 × 한 회원. 그 주에 메일을 1통 이상 받은 회원만 나온다.
-- Looker에서 소화율 구간(digest_bucket)별 회원 수는 레코드 수(또는 member_id 고유 개수)로 센다.
--
-- 정의
--   received_count        그 주에 도착한 아티클 수 (core.article.arrived_date_time, KST)
--   read_count            그중 지금까지 한 번이라도 읽은 수
--   read_within_7d_count  그중 도착 후 7일 안에 읽은 수. 주마다 읽을 시간이 같도록 소화율은 이 값으로 낸다
--   digest_rate           read_within_7d_count / received_count
--   next_2w_reads         다음 2주(week_start+7 ~ +20일) 동안 읽은 수 (어떤 아티클이든)
--   churned_next_2w       다음 2주가 다 지났을 때만 값이 있다. 다음 2주 읽음 0이면 TRUE
--
-- 한계
--   * 운영 DB에서 오래된 아티클이 지워져 있어 2026-10 이전은 받은 수가 크게 빠진다. 그래서 2026-10-05 주부터 낸다.
--   * 탈퇴 회원은 core.member에서 빠지므로 제외된다(이탈 비율이 실제보다 낮게 보일 수 있다).
--   * 이번 주(진행 중)는 빼고, 지난주는 일요일 도착분의 7일이 아직 안 지났을 수 있다(settled = FALSE).
CREATE OR REPLACE VIEW `bombom-analytics.mart.inbox_digest` AS
WITH params AS (
  SELECT
    DATE '2026-10-05' AS first_week,
    CURRENT_DATE('Asia/Seoul') AS today,
    DATE_TRUNC(CURRENT_DATE('Asia/Seoul'), WEEK(MONDAY)) AS this_week
),
received AS (
  SELECT
    a.member_id,
    a.id AS article_id,
    a.arrived_date_time,
    DATE_TRUNC(DATE(a.arrived_date_time), WEEK(MONDAY)) AS week_start
  FROM `bombom-analytics.core.article` a
  JOIN `bombom-analytics.mart.member_base` m USING (member_id)
  CROSS JOIN params p
  WHERE a.arrived_date_time >= DATETIME(p.first_week)
    AND a.arrived_date_time < DATETIME(p.this_week)
),
first_read AS (
  SELECT member_id, article_id, MIN(read_at) AS first_read_at
  FROM `bombom-analytics.core.article_read_history`
  GROUP BY 1, 2
),
member_week AS (
  SELECT
    r.week_start,
    r.member_id,
    COUNT(*) AS received_count,
    COUNTIF(f.first_read_at IS NOT NULL) AS read_count,
    COUNTIF(f.first_read_at < DATETIME_ADD(r.arrived_date_time, INTERVAL 7 DAY)) AS read_within_7d_count
  FROM received r
  LEFT JOIN first_read f USING (member_id, article_id)
  GROUP BY 1, 2
),
reads_by_week AS (
  SELECT member_id, DATE_TRUNC(DATE(read_at), WEEK(MONDAY)) AS week_start, COUNT(*) AS reads
  FROM `bombom-analytics.core.article_read_history`
  GROUP BY 1, 2
),
scored AS (
  SELECT
    mw.*,
    ROUND(SAFE_DIVIDE(mw.read_within_7d_count, mw.received_count), 4) AS digest_rate,
    IFNULL(cur.reads, 0) AS week_reads,
    IFNULL(n1.reads, 0) + IFNULL(n2.reads, 0) AS next_2w_reads
  FROM member_week mw
  LEFT JOIN reads_by_week cur ON cur.member_id = mw.member_id AND cur.week_start = mw.week_start
  LEFT JOIN reads_by_week n1 ON n1.member_id = mw.member_id AND n1.week_start = DATE_ADD(mw.week_start, INTERVAL 7 DAY)
  LEFT JOIN reads_by_week n2 ON n2.member_id = mw.member_id AND n2.week_start = DATE_ADD(mw.week_start, INTERVAL 14 DAY)
)
SELECT
  s.week_start,
  s.member_id,
  s.received_count,
  s.read_count,
  s.read_within_7d_count,
  s.digest_rate,
  CASE
    WHEN s.read_within_7d_count = 0 THEN 1
    WHEN s.digest_rate <= 0.25 THEN 2
    WHEN s.digest_rate <= 0.50 THEN 3
    WHEN s.digest_rate <= 0.75 THEN 4
    ELSE 5
  END AS digest_bucket_order,
  CASE
    WHEN s.read_within_7d_count = 0 THEN '0%'
    WHEN s.digest_rate <= 0.25 THEN '1-25%'
    WHEN s.digest_rate <= 0.50 THEN '25-50%'
    WHEN s.digest_rate <= 0.75 THEN '50-75%'
    ELSE '75-100%'
  END AS digest_bucket,
  s.week_reads,
  s.next_2w_reads,
  DATE_ADD(s.week_start, INTERVAL 14 DAY) <= p.today AS settled,
  IF(DATE_ADD(s.week_start, INTERVAL 21 DAY) <= p.today, s.next_2w_reads = 0, NULL) AS churned_next_2w
FROM scored s
CROSS JOIN params p
