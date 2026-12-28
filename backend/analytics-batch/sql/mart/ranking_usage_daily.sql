-- 랭킹 화면·메인 위젯 사용 (GA4 웹, KST).
--
--   mart.ranking_usage_daily        한 줄 = 하루 × 구간(stage). 배포일 12/26만 예고·운영 두 줄이다
--   mart.ranking_usage_click_daily  한 줄 = 하루 × 구간 × 이벤트 × 위치 × 라벨. 라벨별 막대그래프용
--                                   리그 단계 라벨은 옛 이름 VIBRANIUM을 AURORA(오로라)로 합친다(서버 LeagueTier와 같다)
--
-- 이벤트 (client web/src/libs/googleAnalytics/rankingAnalytics.ts, event_category = 'Ranking')
--   랭킹 메뉴 클릭(라벨 = 기기) · 랭킹 탭 클릭 · 랭킹 항목 클릭 · 리그 단계 클릭(라벨 = 단계) · 랭킹 노출(메인 위젯 50% 이상 보임)
--   랭킹 예고 화면 노출: 예고 기간에만 있었다. 실제 화면에는 노출 이벤트가 없어서 방문은 두 구간 모두 page_view(/ranking)로 센다
--   event_category가 session_start·first_visit에도 붙어 있어 이벤트 이름으로 거른다
--
-- 칸 (mart.ranking_usage_daily)
--   stage                       예고(12/14 ~ 12/26 23:22) / 운영(그 뒤)
--   visitors, ranking_visitors  웹 방문자, 그중 랭킹 화면 방문자 (브라우저 기준 user_pseudo_id). ranking_visit_rate = 둘의 비율
--   ranking_page_views          운영 화면은 탭·정렬을 누를 때도 주소가 바뀌어 늘어난다. 화면 인기 비교에는 방문자를 쓴다
--   menu_clicks, menu_click_users          상단·하단 메뉴의 랭킹 클릭
--   page_tab_*                             랭킹 화면 위쪽 탭 클릭 (league, reading_king, newsletter)
--   page_subtab_clicks                     랭킹 화면 안쪽 탭 클릭 (monthly, streak, rookie, yearly, subscriber_count, read_rate)
--   widget_tab_*                           메인 위젯 탭 클릭 (league, monthly, streak)
--   item_clicks, league_guide_clicks       항목 클릭 전체, 그중 리그 안내 열기
--   tier_clicks, tier_click_users          리그 단계 클릭 (화면 + 위젯)
--   widget_impressions, widget_impression_users
--   menu_click_people, tier_click_people, page_tab_*_click_people  위 클릭을 누른 사람 수. 회원 번호가 있으면 회원, 없으면 브라우저로 센다.
--                               *_click_users는 브라우저 수라 한 회원이 휴대폰과 PC를 함께 쓰면 둘로 센다
--   tier_clicks_top_person      리그 단계를 가장 많이 누른 한 사람의 클릭 수. tier_clicks와 가까우면 한 사람에게 몰린 것이다
--   members, read_members                  로그인해서 방문한 회원, 그중 그날 읽은 회원
--   ranking_members, ranking_read_members, ranking_reads  랭킹 화면에 온 회원, 그중 그날 읽은 회원, 그날 읽은 수
--
-- 한계
--   * GA4 내보내기는 하루 늦다. 아직 없는 날은 줄이 없을 뿐 뷰는 깨지지 않는다.
--   * 앱 화면도 웹뷰라 여기에 들어오지만 로그인 식별이 안 된 방문은 회원 칸에서 빠진다.
--   * 12/26의 "그날 읽은" 칸은 하루 전체 읽기라 두 줄에 같은 회원이 겹칠 수 있다.
--   * 읽는 회원일수록 랭킹도 많이 본다. ranking_read_rate가 read_rate보다 높아도 랭킹이 읽게 만들었다는 뜻은 아니다.
--   * 클릭이 많은 사람이 팀 계정인지는 구분할 수 없어 빼지 않았다. 클릭 수만 보지 말고 사람 수와 tier_clicks_top_person을 함께 본다.
--   * 로그인 전후로 나눠 누른 사람은 둘로 센다.
--   * 배포 직후(12/26 23시대)는 방문자 몇 명에게 클릭이 몰려 있다. 12/26 운영 줄은 사용량으로 읽지 않는다.

CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_usage_daily` AS
WITH base AS (
  SELECT preview_start_date, launched_at
  FROM `bombom-analytics.mart.ranking_effect_period`
  LIMIT 1
),
raw_events AS (
  SELECT
    PARSE_DATE('%Y%m%d', event_date) AS stat_date,
    DATETIME(TIMESTAMP_MICROS(event_timestamp), 'Asia/Seoul') AS event_at,
    event_name,
    user_pseudo_id,
    SAFE_CAST(user_id AS INT64) AS member_id,
    IFNULL(NULLIF(user_id, ''), user_pseudo_id) AS person,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'event_label') AS label,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'page_location') AS page_location
  FROM `bombom-analytics.analytics_509165076.events_*`
  -- 읽는 양을 줄이는 하한일 뿐이다. 실제 시작일은 아래에서 ranking_effect_period로 정한다
  WHERE REGEXP_CONTAINS(_TABLE_SUFFIX, r'^\d{8}$') AND _TABLE_SUFFIX >= '20261201'
),
events AS (
  SELECT
    e.*,
    IF(e.event_at < b.launched_at, '예고', '운영') AS stage,
    REGEXP_CONTAINS(e.page_location, r'^https?://[^/]+/ranking/?([?#]|$)') AS on_ranking_page
  FROM raw_events e
  CROSS JOIN base b
  WHERE e.stat_date >= b.preview_start_date
    AND REGEXP_CONTAINS(e.page_location, r'^https?://www\.bombom\.news(/|$)')
),
usage AS (
  SELECT
    stat_date,
    stage,
    COUNT(DISTINCT IF(event_name = 'page_view', user_pseudo_id, NULL)) AS visitors,
    COUNT(DISTINCT IF(event_name = 'page_view' AND on_ranking_page, user_pseudo_id, NULL)) AS ranking_visitors,
    COUNTIF(event_name = 'page_view' AND on_ranking_page) AS ranking_page_views,
    COUNTIF(event_name = '랭킹 메뉴 클릭') AS menu_clicks,
    COUNT(DISTINCT IF(event_name = '랭킹 메뉴 클릭', user_pseudo_id, NULL)) AS menu_click_users,
    COUNTIF(event_name = '랭킹 탭 클릭' AND on_ranking_page AND label = 'league') AS page_tab_league_clicks,
    COUNTIF(event_name = '랭킹 탭 클릭' AND on_ranking_page AND label = 'reading_king') AS page_tab_reading_king_clicks,
    COUNTIF(event_name = '랭킹 탭 클릭' AND on_ranking_page AND label = 'newsletter') AS page_tab_newsletter_clicks,
    COUNTIF(event_name = '랭킹 탭 클릭' AND on_ranking_page
      AND label NOT IN ('league', 'reading_king', 'newsletter')) AS page_subtab_clicks,
    COUNTIF(event_name = '랭킹 탭 클릭' AND NOT on_ranking_page AND label = 'league') AS widget_tab_league_clicks,
    COUNTIF(event_name = '랭킹 탭 클릭' AND NOT on_ranking_page AND label = 'monthly') AS widget_tab_monthly_clicks,
    COUNTIF(event_name = '랭킹 탭 클릭' AND NOT on_ranking_page AND label = 'streak') AS widget_tab_streak_clicks,
    COUNTIF(event_name = '랭킹 항목 클릭') AS item_clicks,
    COUNTIF(event_name = '랭킹 항목 클릭' AND label = 'league_guide') AS league_guide_clicks,
    COUNTIF(event_name = '리그 단계 클릭') AS tier_clicks,
    COUNT(DISTINCT IF(event_name = '리그 단계 클릭', user_pseudo_id, NULL)) AS tier_click_users,
    COUNT(DISTINCT IF(event_name = '랭킹 메뉴 클릭', person, NULL)) AS menu_click_people,
    COUNT(DISTINCT IF(event_name = '리그 단계 클릭', person, NULL)) AS tier_click_people,
    COUNT(DISTINCT IF(event_name = '랭킹 탭 클릭' AND on_ranking_page AND label = 'league', person, NULL))
      AS page_tab_league_click_people,
    COUNT(DISTINCT IF(event_name = '랭킹 탭 클릭' AND on_ranking_page AND label = 'reading_king', person, NULL))
      AS page_tab_reading_king_click_people,
    COUNT(DISTINCT IF(event_name = '랭킹 탭 클릭' AND on_ranking_page AND label = 'newsletter', person, NULL))
      AS page_tab_newsletter_click_people,
    COUNTIF(event_name = '랭킹 노출') AS widget_impressions,
    COUNT(DISTINCT IF(event_name = '랭킹 노출', user_pseudo_id, NULL)) AS widget_impression_users
  FROM events
  GROUP BY 1, 2
),
tier_top AS (
  SELECT stat_date, stage, MAX(clicks) AS tier_clicks_top_person
  FROM (
    SELECT stat_date, stage, person, COUNT(*) AS clicks
    FROM events
    WHERE event_name = '리그 단계 클릭'
    GROUP BY 1, 2, 3
  )
  GROUP BY 1, 2
),
member_visits AS (
  SELECT stat_date, stage, member_id, LOGICAL_OR(on_ranking_page) AS visited_ranking
  FROM events
  WHERE event_name = 'page_view' AND member_id IS NOT NULL
  GROUP BY 1, 2, 3
),
reads AS (
  SELECT DATE(read_at) AS stat_date, member_id, COUNT(*) AS reads
  FROM `bombom-analytics.core.article_read_history`
  GROUP BY 1, 2
),
member_reads AS (
  SELECT
    v.stat_date,
    v.stage,
    COUNT(*) AS members,
    COUNT(r.member_id) AS read_members,
    COUNTIF(v.visited_ranking) AS ranking_members,
    COUNTIF(v.visited_ranking AND r.member_id IS NOT NULL) AS ranking_read_members,
    IFNULL(SUM(IF(v.visited_ranking, r.reads, 0)), 0) AS ranking_reads
  FROM member_visits v
  LEFT JOIN reads r USING (stat_date, member_id)
  GROUP BY 1, 2
)
SELECT
  u.stat_date,
  u.stage,
  p.period,
  p.is_holiday,
  u.visitors,
  u.ranking_visitors,
  ROUND(SAFE_DIVIDE(u.ranking_visitors, u.visitors), 4) AS ranking_visit_rate,
  u.* EXCEPT (stat_date, stage, visitors, ranking_visitors),
  IFNULL(t.tier_clicks_top_person, 0) AS tier_clicks_top_person,
  IFNULL(m.members, 0) AS members,
  IFNULL(m.read_members, 0) AS read_members,
  ROUND(SAFE_DIVIDE(m.read_members, m.members), 4) AS read_rate,
  IFNULL(m.ranking_members, 0) AS ranking_members,
  IFNULL(m.ranking_read_members, 0) AS ranking_read_members,
  ROUND(SAFE_DIVIDE(m.ranking_read_members, m.ranking_members), 4) AS ranking_read_rate,
  IFNULL(m.ranking_reads, 0) AS ranking_reads,
  ROUND(SAFE_DIVIDE(m.ranking_reads, m.ranking_members), 2) AS ranking_reads_per_member
FROM usage u
JOIN `bombom-analytics.mart.ranking_effect_period` p USING (stat_date)
LEFT JOIN tier_top t USING (stat_date, stage)
LEFT JOIN member_reads m USING (stat_date, stage);

CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_usage_click_daily` AS
WITH base AS (
  SELECT preview_start_date, launched_at
  FROM `bombom-analytics.mart.ranking_effect_period`
  LIMIT 1
),
clicks AS (
  SELECT
    PARSE_DATE('%Y%m%d', event_date) AS stat_date,
    DATETIME(TIMESTAMP_MICROS(event_timestamp), 'Asia/Seoul') AS event_at,
    event_name,
    user_pseudo_id,
    IFNULL(NULLIF(user_id, ''), user_pseudo_id) AS person,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'event_label') AS label,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'page_location') AS page_location
  FROM `bombom-analytics.analytics_509165076.events_*`
  WHERE REGEXP_CONTAINS(_TABLE_SUFFIX, r'^\d{8}$') AND _TABLE_SUFFIX >= '20261201'
    AND event_name IN ('랭킹 메뉴 클릭', '랭킹 탭 클릭', '랭킹 항목 클릭', '리그 단계 클릭')
)
SELECT
  c.stat_date,
  IF(c.event_at < b.launched_at, '예고', '운영') AS stage,
  c.event_name,
  CASE
    WHEN c.event_name = '랭킹 메뉴 클릭' THEN '메뉴'
    WHEN REGEXP_CONTAINS(c.page_location, r'^https?://[^/]+/ranking/?([?#]|$)') THEN '랭킹 화면'
    ELSE '메인 위젯 등'
  END AS place,
  IF(c.event_name = '리그 단계 클릭' AND c.label = 'VIBRANIUM', 'AURORA', c.label) AS label,
  COUNT(*) AS clicks,
  COUNT(DISTINCT c.user_pseudo_id) AS click_users,
  COUNT(DISTINCT c.person) AS click_people
FROM clicks c
CROSS JOIN base b
WHERE c.stat_date >= b.preview_start_date
  AND REGEXP_CONTAINS(c.page_location, r'^https?://www\.bombom\.news(/|$)')
GROUP BY 1, 2, 3, 4, 5;
