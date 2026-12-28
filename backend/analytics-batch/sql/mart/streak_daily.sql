-- 연속 읽기 유지 분포와 보호막 사용률 (날짜별, KST).
--
-- 아직 만들지 않았다. 아래 세 원본 테이블이 BigQuery에 들어온 뒤 실행한다.
--   core.continue_reading_daily_result    (증분) 0시 초기화 때 남기는 전날 판정 결과 READ / NO_ARTICLE, 2026-12-01부터
--   core.continue_reading_shield_history  (증분) 보호막 GRANT / USE 이력
--   raw.continue_reading_realtime         (전체 교체) 회원별 현재 연속 일수. raw에 실행마다 전체본이 남아 날짜별 분포를 낼 수 있다
--
-- 반영 순서 (배치 코드 수정이 필요해 운영에는 아직 안 했다)
--   1. 이 브랜치의 core.py(TableSpec 3개)를 dev Lambda에 배포하고 dev에서 적재 확인
--   2. 운영 읽기 전용 계정에 열 권한:
--        GRANT SELECT (id, member_id, result_date, result, created_at) ON bombom.continue_reading_daily_result TO 'analytics_ro'@'10.0.%';
--        GRANT SELECT (id, member_id, type, reason, event_date, quantity, created_at) ON bombom.continue_reading_shield_history TO 'analytics_ro'@'10.0.%';
--        GRANT SELECT (id, member_id, day_count, max_day_count, updated_at) ON bombom.continue_reading_realtime TO 'analytics_ro'@'10.0.%';
--   3. 운영 Lambda 코드 배포 + TABLES에 continue_reading_daily_result,continue_reading_shield_history,continue_reading_realtime 추가
--   4. 다음 날 01:00 적재 뒤 이 파일 실행
--
-- 날짜 기준(stat_date): 0시 배치가 판정한 날. 서버는 0시에 "어제"를 판정해
--   - 어제 읽었으면 daily_result READ, 평일인데 받은 메일이 없으면 NO_ARTICLE
--   - 연속 중인데 안 읽었으면 보호막을 쓰거나(shield_history USE, event_date = 어제) 연속 일수를 0으로 만든다
-- 분석 배치는 01:00 KST에 돌아서, 그날 찍은 realtime 전체본은 "어제 판정이 끝난 뒤" 상태다. 그래서 stat_date = 적재일 - 1.
--
-- 칸 (mart.streak_daily, 한 줄 = 하루)
--   members                  연속 읽기 행이 있는 회원 수 (loadtest 제외)
--   active_streak_members    연속 일수 1 이상인 회원 수
--   streak_0 ... streak_30_plus  연속 일수 구간별 회원 수 (0 / 1-2 / 3-6 / 7-13 / 14-29 / 30+)
--   avg_active_day_count, median_active_day_count  연속 중인 회원의 연속 일수
--   read_members             그날 읽어서 연속이 이어진 회원 (READ)
--   no_article_members       평일인데 받은 메일이 없어 끊기지 않은 회원 (NO_ARTICLE)
--   shield_used_members      그날 보호막으로 연속을 지킨 회원 (USE)
--   broken_members           전날 연속 중이었는데 그날 판정으로 0이 된 회원 (전날·당일 realtime 전체본 비교)
--   shield_save_rate         shield_used / (shield_used + broken) = 끊길 뻔한 회원 중 보호막으로 지킨 비율
--   shield_use_rate          shield_used / 전날 연속 중인 회원
--
-- 한계
--   * realtime 분포·끊김 수는 배치에 추가한 날부터만 있다(과거 분포는 복원할 수 없다). 하루라도 배치가 빠지면 그날 끊김 수는 NULL.
--   * 같은 날 배치를 여러 번 돌리면 그날 마지막 실행의 전체본을 쓴다.
--   * daily_result는 2026-12-01부터 기록. 주말·공휴일은 판정 기록이 없다(holiday 테이블로 알 수 있으나 옮기지 않음).
--   * 탈퇴 회원은 운영에서 지워지고 member_base에서 빠진다.

CREATE OR REPLACE VIEW `bombom-analytics.mart.streak_daily` AS
WITH snapshot_runs AS (
  -- 적재일(KST)마다 마지막 실행 하나
  SELECT DATE(_extracted_at, 'Asia/Seoul') AS load_date, ARRAY_AGG(_run_id ORDER BY _extracted_at DESC LIMIT 1)[OFFSET(0)] AS run_id
  FROM `bombom-analytics.raw.continue_reading_realtime`
  GROUP BY 1
),
snapshot AS (
  SELECT DATE_SUB(s.load_date, INTERVAL 1 DAY) AS stat_date, r.member_id, r.day_count
  FROM snapshot_runs s
  JOIN `bombom-analytics.raw.continue_reading_realtime` r ON r._run_id = s.run_id
  JOIN `bombom-analytics.mart.member_base` m ON m.member_id = r.member_id
  -- 같은 실행 안에서 겹침 없이 한 번씩 읽지만, 혹시 모를 중복을 막는다
  QUALIFY ROW_NUMBER() OVER (PARTITION BY s.load_date, r.member_id ORDER BY r._extracted_at DESC) = 1
),
distribution AS (
  SELECT
    stat_date,
    COUNT(*) AS members,
    COUNTIF(day_count > 0) AS active_streak_members,
    COUNTIF(day_count = 0) AS streak_0,
    COUNTIF(day_count BETWEEN 1 AND 2) AS streak_1_2,
    COUNTIF(day_count BETWEEN 3 AND 6) AS streak_3_6,
    COUNTIF(day_count BETWEEN 7 AND 13) AS streak_7_13,
    COUNTIF(day_count BETWEEN 14 AND 29) AS streak_14_29,
    COUNTIF(day_count >= 30) AS streak_30_plus,
    ROUND(AVG(IF(day_count > 0, day_count, NULL)), 2) AS avg_active_day_count,
    APPROX_QUANTILES(IF(day_count > 0, day_count, NULL), 2)[OFFSET(1)] AS median_active_day_count
  FROM snapshot
  GROUP BY 1
),
broken AS (
  SELECT
    today.stat_date,
    COUNTIF(prev.day_count > 0) AS prev_active_streak_members,
    COUNTIF(prev.day_count > 0 AND today.day_count = 0) AS broken_members
  FROM snapshot today
  JOIN snapshot prev
    ON prev.member_id = today.member_id
   AND prev.stat_date = DATE_SUB(today.stat_date, INTERVAL 1 DAY)
  GROUP BY 1
),
results AS (
  SELECT
    d.result_date AS stat_date,
    COUNTIF(d.result = 'READ') AS read_members,
    COUNTIF(d.result = 'NO_ARTICLE') AS no_article_members
  FROM `bombom-analytics.core.continue_reading_daily_result` d
  JOIN `bombom-analytics.mart.member_base` m USING (member_id)
  GROUP BY 1
),
shields AS (
  SELECT h.event_date AS stat_date, COUNT(DISTINCT h.member_id) AS shield_used_members
  FROM `bombom-analytics.core.continue_reading_shield_history` h
  JOIN `bombom-analytics.mart.member_base` m USING (member_id)
  WHERE h.type = 'USE'
  GROUP BY 1
)
SELECT
  stat_date,
  d.members,
  d.active_streak_members,
  d.streak_0,
  d.streak_1_2,
  d.streak_3_6,
  d.streak_7_13,
  d.streak_14_29,
  d.streak_30_plus,
  d.avg_active_day_count,
  d.median_active_day_count,
  IFNULL(r.read_members, 0) AS read_members,
  IFNULL(r.no_article_members, 0) AS no_article_members,
  IFNULL(s.shield_used_members, 0) AS shield_used_members,
  b.broken_members,
  b.prev_active_streak_members,
  ROUND(SAFE_DIVIDE(IFNULL(s.shield_used_members, 0), IFNULL(s.shield_used_members, 0) + b.broken_members), 4) AS shield_save_rate,
  ROUND(SAFE_DIVIDE(IFNULL(s.shield_used_members, 0), b.prev_active_streak_members), 4) AS shield_use_rate
FROM distribution d
FULL JOIN results r USING (stat_date)
FULL JOIN shields s USING (stat_date)
LEFT JOIN broken b USING (stat_date)
WHERE stat_date >= DATE '2026-11-30';

-- 같은 분포를 Looker 막대그래프용으로 세로로 편 뷰 (한 줄 = 하루 × 연속 일수 구간).
CREATE OR REPLACE VIEW `bombom-analytics.mart.streak_distribution_daily` AS
SELECT d.stat_date, b.bucket_order, b.bucket, b.members
FROM `bombom-analytics.mart.streak_daily` d,
UNNEST([
  STRUCT(1 AS bucket_order, '0' AS bucket, d.streak_0 AS members),
  STRUCT(2, '1-2', d.streak_1_2),
  STRUCT(3, '3-6', d.streak_3_6),
  STRUCT(4, '7-13', d.streak_7_13),
  STRUCT(5, '14-29', d.streak_14_29),
  STRUCT(6, '30+', d.streak_30_plus)
]) AS b
WHERE b.members IS NOT NULL;
