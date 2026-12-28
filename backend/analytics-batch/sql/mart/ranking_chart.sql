-- Looker Studio '랭킹 효과' 페이지 전용 뷰. 계산은 ranking_effect_*·ranking_usage_daily가 하고 여기서는 차트 모양으로만 바꾼다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_chart_summary` AS
WITH s AS (
  SELECT * FROM `bombom-analytics.mart.ranking_effect_summary`
  WHERE metric IN ('읽은 회원 수','읽은 수','1인당 읽은 수 (중앙값)','1인당 읽은 날 수','주 3일 이상 읽은 비율','주 5일 이상 읽은 비율','도착한 날 읽은 비율','다음 주에도 읽은 비율','30일 이상 쉬다 돌아온 회원 수')
)
SELECT a.sort_order, CONCAT(REPLACE(REPLACE(a.metric, '30일 이상 쉬다 돌아온 회원 수', '30일 쉬고 돌아온 수'), ' (중앙값)', ' 중앙값'), ' (', a.unit, ')') AS metric,
  a.before_avg AS all_before, a.after_avg AS all_after, ROUND(a.change_rate, 1) AS all_change_pct,
  b.before_avg AS same_before, b.after_avg AS same_after, ROUND(b.change_rate, 1) AS same_change_pct,
  a.after_weeks,
  -- 랭킹이 없던 때처럼 줄었다면 나왔을 변화율. 같은 회원의 읽은 회원 수에만 있고, same_change_pct는 0이 아니라 이 값과 견준다
  b.usual_change_rate AS same_usual_change_pct
FROM s a LEFT JOIN s b ON b.metric = a.metric AND b.scope = '같은 회원'
WHERE a.scope = '전체 회원';

-- 비율은 Looker에서 바로 읽히게 % 숫자(0~100)로 둔다.
-- 끝난 주만 보여 준다. 진행 중인 주는 덜 쌓여 줄어든 것처럼 보인다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_chart_weekly` AS
SELECT w.week_start, CONCAT(CAST(w.period_order AS STRING), '. ', w.period) AS period,
  w.read_members, w.reads, ROUND(w.read3_rate*100,1) AS read3_rate, ROUND(w.read5_rate*100,1) AS read5_rate, ROUND(w.arrival_day_rate*100,1) AS arrival_day_rate,
  -- 다음 주가 다른 기간이면 전후가 섞이지만 추세용이라 그대로 둔다
  ROUND(w.next_week_rate*100,1) AS next_week_rate,
  s.read_members AS same_read_members, ROUND(s.read3_member_rate*100,1) AS same_read3_member_rate
FROM `bombom-analytics.mart.ranking_effect_weekly` w
LEFT JOIN `bombom-analytics.mart.ranking_effect_same_members` s USING (week_start)
WHERE w.is_completed;

-- 클릭 수는 몇 사람에게 몰릴 수 있어 사람 수(*_click_people)와 함께 본다. tier_clicks_top_person은 가장 많이 누른 한 사람의 클릭 수다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.ranking_chart_usage_daily` AS
SELECT stat_date, IF(stage = '예고', '1. 예고 화면', '2. 실제 랭킹') AS stage,
  ranking_visitors, visitors,
  -- 배포일 운영 구간은 38분뿐이라 비율을 비운다. 두 구간의 비율이 한 막대로 더해지는 것도 막는다
  IF(stat_date = '2026-12-26' AND stage = '운영', NULL, ROUND(ranking_visit_rate*100,1)) AS ranking_visit_rate, menu_clicks, tier_clicks,
  page_tab_league_clicks, page_tab_reading_king_clicks, page_tab_newsletter_clicks,
  menu_click_people, tier_click_people, tier_clicks_top_person,
  page_tab_league_click_people, page_tab_reading_king_click_people, page_tab_newsletter_click_people
FROM `bombom-analytics.mart.ranking_usage_daily`;
