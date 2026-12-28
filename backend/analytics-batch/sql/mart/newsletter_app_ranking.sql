-- 앱 랭킹 탭의 뉴스레터 순위를 날짜별로 본다. 한 줄 = 날짜 × 정렬 기준 × 연령대 × 뉴스레터.
--
-- 아직 만들지 않았다. core.newsletter_ranking이 들어온 뒤 실행한다.
--   1. sql/grants/analytics_ro_pending_grants.sql 구역 3 실행
--   2. 배치 Lambda 배포 + TABLES에 newsletter_ranking 추가
--   3. 다음 01:00 적재 뒤 이 파일 실행
--
-- mart.newsletter_ranking과 다르다. 그 뷰는 구독자 × 읽은 비율로 만든 분석용 순위이고,
-- 이 뷰는 서버가 매일 4시 20분에 매겨 앱에 보여 준 순위 그대로다(NewsletterRankingAggregationService).
--
-- 칸
--   ranked_date            순위를 매긴 날(KST). 배치가 01:00에 돌아 오늘 순위는 내일 들어온다
--   sort_type, sort_name   SUBSCRIBER_COUNT 구독자순 / READ_RATE 읽은 비율순(어제까지 30일 동안 도착한 글 기준)
--   age_group, age_group_name  ALL 전체 / 연령대. 생년월일을 등록한 회원만 연령대에 들어간다
--   rank_order             순위. 값이 같으면 공동 순위이고 다음 순위는 그만큼 건너뛴다
--   previous_ranked_date   견준 날짜. 순위가 있는 바로 앞 날짜이고 보통 전날이다
--   previous_rank, rank_change  앞 순위와 오른 계단 수. 양수면 오름, 음수면 내림, 견줄 순위가 없으면 NULL
--   is_new                 앞 날짜의 순위에 없다가 들어왔는지. 첫날은 견줄 날짜가 없어 FALSE다(서버 PreviousRanks와 같다)
--   newsletter_status      지금 상태. 앱은 볼 때 ACTIVE만 보여 주지만 지난 순위에서는 빼지 않는다
--
-- 한계
--   * 적재를 시작한 날의 하루 전부터만 있다.
--   * 배치가 빠뜨린 날짜가 있으면 그 앞 날짜와 견주므로 앱에 보인 변동과 다를 수 있다. previous_ranked_date로 확인한다.
--   * 순위에서 빠진 뉴스레터는 그날 줄이 없다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.newsletter_app_ranking_daily` AS
WITH ranking AS (
  SELECT ranked_date, sort_type, age_group, newsletter_id, rank_order
  FROM `bombom-analytics.core.newsletter_ranking`
  -- 운영에서 하루치를 지우고 다시 매기면 id만 다른 줄이 core에 함께 남는다. 나중 것을 쓴다
  QUALIFY ROW_NUMBER() OVER (PARTITION BY ranked_date, sort_type, age_group, newsletter_id ORDER BY id DESC) = 1
),
dates AS (
  SELECT ranked_date, LAG(ranked_date) OVER (ORDER BY ranked_date) AS previous_ranked_date
  FROM (SELECT DISTINCT ranked_date FROM ranking)
)
SELECT
  r.ranked_date,
  s.sort_order,
  r.sort_type,
  s.sort_name,
  g.age_group_order,
  r.age_group,
  g.age_group_name,
  r.newsletter_id,
  n.name AS newsletter_name,
  c.name AS category_name,
  n.status AS newsletter_status,
  r.rank_order,
  d.previous_ranked_date,
  p.rank_order AS previous_rank,
  p.rank_order - r.rank_order AS rank_change,
  d.previous_ranked_date IS NOT NULL AND p.newsletter_id IS NULL AS is_new
FROM ranking r
JOIN dates d USING (ranked_date)
LEFT JOIN ranking p
  ON p.ranked_date = d.previous_ranked_date
  AND p.sort_type = r.sort_type
  AND p.age_group = r.age_group
  AND p.newsletter_id = r.newsletter_id
LEFT JOIN UNNEST([
  STRUCT('SUBSCRIBER_COUNT' AS sort_type, 1 AS sort_order, '구독자순' AS sort_name),
  STRUCT('READ_RATE', 2, '읽은 비율순')
]) AS s ON s.sort_type = r.sort_type
LEFT JOIN UNNEST([
  STRUCT('ALL' AS age_group, 1 AS age_group_order, '전체' AS age_group_name),
  STRUCT('AGE10S', 2, '10대'),
  STRUCT('AGE20S', 3, '20대'),
  STRUCT('AGE30S', 4, '30대'),
  STRUCT('AGE40S', 5, '40대'),
  STRUCT('AGE50PLUS', 6, '50대 이상')
]) AS g ON g.age_group = r.age_group
LEFT JOIN `bombom-analytics.core.newsletter` n ON n.id = r.newsletter_id
LEFT JOIN `bombom-analytics.core.category` c ON c.id = n.category_id;
