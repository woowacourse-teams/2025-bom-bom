-- 검색 유입 → 가입 전환.
-- 서치콘솔은 사람 단위로 GA4·DB와 이을 수 없어서, 같은 날짜·같은 페이지 기준으로 나란히 놓는다.
--
-- 뷰 두 개
--   mart.search_signup_funnel   한 줄 = 하루. 서치콘솔(사이트 전체) + GA4 자연 검색 세션·가입 + DB 가입 경로 SEARCH
--   mart.search_landing_daily   한 줄 = 하루 × 페이지(경로). 서치콘솔 페이지별 클릭·노출 + GA4 자연 검색 랜딩 세션·가입
--
-- GA4 정의
--   자연 검색 세션: 웹 session_start 이벤트의 session_traffic_source_last_click.cross_channel_campaign
--                  .default_channel_group = 'Organic Search' (google, naver, bing, m.search.naver.com 등)
--   랜딩 페이지(landing_page): 호스트 + 경로. 쿼리·끝 슬래시는 빼고, /blog/post/N/제목 · /newsletters/N/이름 은
--                  번호까지만 남긴다(서치콘솔은 한글을 %인코딩, GA4는 풀어서 저장해 제목 부분이 서로 안 맞는다)
--   ga_google_organic_sessions: 그중 구글에서 온 세션. 서치콘솔(구글만 집계)과 나란히 비교할 때 쓴다
--   search_signup_funnel의 GA4 칸은 www.bombom.news 랜딩만 센다(매일메일 maeilmail.bombom.news 제외).
--   서치콘솔은 도메인 속성(sc-domain:bombom.news)이라 사이트 합계에 매일메일이 섞인다(11월 클릭의 약 7%).
--   가입: GA4 이벤트 sign_up(method = oauth, user_id = 회원 번호). DB 가입 수와 날짜별로 거의 같다(실측 11/19~11/30).
--   same_session_signups: 그 세션 안에서 sign_up
--   signups_7d: 그 세션 시작 뒤 7일 안에 같은 브라우저(user_pseudo_id)에서 sign_up (OAuth 로그인 뒤 돌아오면
--               세션이 새로 잡히는 경우가 있어 세션 안 전환만 보면 적게 나온다)
--
-- 한계
--   * 서치콘솔 data_date는 미국 태평양 시간 기준 날짜다. GA4·DB 날짜는 KST라 하루 경계가 17시간 어긋난다.
--   * 서치콘솔은 11/18부터, 이틀 정도 늦게 들어온다. GA4는 웹만, 하루 늦게 들어온다. 가입(sign_up)은 11/19부터 있다.
--   * 앱 이벤트에는 user_id가 없고 앱 검색 유입은 의미가 없어 웹만 본다.
--   * 서치콘솔 페이지 표(url_impression)는 개인정보 보호로 일부 검색어 행이 빠져 사이트 표 합계보다 작다.
--   * member_signup_source = 'SEARCH'는 가입 직후 모달에서 본인이 고른 답이라 응답한 회원만 잡힌다(11/23 배포 이후).

CREATE OR REPLACE VIEW `bombom-analytics.mart.search_signup_funnel` AS
WITH sc AS (
  SELECT
    data_date AS date,
    SUM(impressions) AS sc_impressions,
    SUM(clicks) AS sc_clicks,
    ROUND(SAFE_DIVIDE(SUM(sum_top_position), SUM(impressions)) + 1, 2) AS sc_avg_position
  FROM `bombom-analytics.searchconsole.searchdata_site_impression`
  WHERE search_type = 'WEB'
  GROUP BY 1
),
ga_events AS (
  SELECT
    user_pseudo_id,
    event_name,
    TIMESTAMP_MICROS(event_timestamp) AS event_ts,
    (SELECT value.int_value FROM UNNEST(event_params) WHERE key = 'ga_session_id') AS session_id,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'page_location') AS page_location,
    session_traffic_source_last_click.cross_channel_campaign.default_channel_group AS channel_group,
    session_traffic_source_last_click.cross_channel_campaign.source AS search_engine
  FROM `bombom-analytics.analytics_509165076.events_*`
  WHERE platform = 'WEB' AND event_name IN ('session_start', 'sign_up')
),
organic_sessions AS (
  SELECT user_pseudo_id, session_id, MIN(event_ts) AS session_ts, ANY_VALUE(search_engine) AS search_engine
  FROM ga_events
  WHERE event_name = 'session_start' AND channel_group = 'Organic Search'
    AND STARTS_WITH(page_location, 'https://www.bombom.news')
  GROUP BY 1, 2
),
signups AS (
  SELECT user_pseudo_id, session_id, event_ts AS signup_ts
  FROM ga_events
  WHERE event_name = 'sign_up'
),
organic_scored AS (
  SELECT
    o.user_pseudo_id,
    o.session_id,
    o.search_engine,
    DATE(o.session_ts, 'Asia/Seoul') AS date,
    LOGICAL_OR(s.session_id = o.session_id) AS same_session_signup,
    LOGICAL_OR(s.signup_ts >= o.session_ts AND s.signup_ts < TIMESTAMP_ADD(o.session_ts, INTERVAL 7 DAY)) AS signup_7d
  FROM organic_sessions o
  LEFT JOIN signups s USING (user_pseudo_id)
  GROUP BY 1, 2, 3, 4
),
ga AS (
  SELECT
    date,
    COUNT(*) AS ga_organic_sessions,
    COUNTIF(search_engine = 'google') AS ga_google_organic_sessions,
    COUNT(DISTINCT user_pseudo_id) AS ga_organic_users,
    COUNTIF(same_session_signup IS TRUE) AS ga_same_session_signups,
    COUNT(DISTINCT IF(signup_7d IS TRUE, user_pseudo_id, NULL)) AS ga_signup_users_7d
  FROM organic_scored
  GROUP BY 1
),
ga_all_signups AS (
  SELECT DATE(signup_ts, 'Asia/Seoul') AS date, COUNT(DISTINCT user_pseudo_id) AS ga_signups_all
  FROM signups
  GROUP BY 1
),
db AS (
  SELECT
    signup_date AS date,
    COUNT(*) AS db_signups_all,
    COUNTIF(signup_source = 'SEARCH') AS db_signups_search_source,
    COUNTIF(signup_source IS NOT NULL) AS db_signups_source_answered
  FROM `bombom-analytics.mart.member_base`
  WHERE signup_date >= DATE '2026-11-16'
  GROUP BY 1
)
SELECT
  date,
  sc.sc_impressions,
  sc.sc_clicks,
  ROUND(SAFE_DIVIDE(sc.sc_clicks, sc.sc_impressions), 4) AS sc_ctr,
  sc.sc_avg_position,
  IFNULL(ga.ga_organic_sessions, 0) AS ga_organic_sessions,
  IFNULL(ga.ga_google_organic_sessions, 0) AS ga_google_organic_sessions,
  IFNULL(ga.ga_organic_users, 0) AS ga_organic_users,
  IFNULL(ga.ga_same_session_signups, 0) AS ga_same_session_signups,
  IFNULL(ga.ga_signup_users_7d, 0) AS ga_signup_users_7d,
  ROUND(SAFE_DIVIDE(ga.ga_signup_users_7d, ga.ga_organic_users), 4) AS ga_organic_signup_rate_7d,
  IFNULL(gs.ga_signups_all, 0) AS ga_signups_all,
  IFNULL(db.db_signups_all, 0) AS db_signups_all,
  IFNULL(db.db_signups_search_source, 0) AS db_signups_search_source,
  IFNULL(db.db_signups_source_answered, 0) AS db_signups_source_answered
FROM sc
FULL JOIN ga USING (date)
FULL JOIN ga_all_signups gs USING (date)
FULL JOIN db USING (date)
WHERE date >= DATE '2026-11-16';

CREATE OR REPLACE VIEW `bombom-analytics.mart.search_landing_daily` AS
WITH sc AS (
  SELECT
    data_date AS date,
    CONCAT(
      REGEXP_EXTRACT(url, r'^https?://([^/?#]+)'),
      REGEXP_REPLACE(
        IFNULL(NULLIF(RTRIM(REGEXP_EXTRACT(url, r'^https?://[^/?#]+([^?#]*)'), '/'), ''), '/'),
        r'^/(blog/post|newsletters)/([0-9]+)/.*$', r'/\1/\2'
      )
    ) AS landing_page,
    SUM(impressions) AS sc_impressions,
    SUM(clicks) AS sc_clicks,
    ROUND(SAFE_DIVIDE(SUM(sum_position), SUM(impressions)) + 1, 2) AS sc_avg_position
  FROM `bombom-analytics.searchconsole.searchdata_url_impression`
  WHERE search_type = 'WEB'
  GROUP BY 1, 2
),
ga_events AS (
  SELECT
    user_pseudo_id,
    event_name,
    TIMESTAMP_MICROS(event_timestamp) AS event_ts,
    (SELECT value.int_value FROM UNNEST(event_params) WHERE key = 'ga_session_id') AS session_id,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'page_location') AS page_location,
    session_traffic_source_last_click.cross_channel_campaign.default_channel_group AS channel_group,
    session_traffic_source_last_click.cross_channel_campaign.source AS search_engine
  FROM `bombom-analytics.analytics_509165076.events_*`
  WHERE platform = 'WEB' AND event_name IN ('session_start', 'sign_up')
),
organic_sessions AS (
  SELECT
    user_pseudo_id,
    session_id,
    MIN(event_ts) AS session_ts,
    ANY_VALUE(search_engine) AS search_engine,
    ARRAY_AGG(page_location IGNORE NULLS ORDER BY event_ts LIMIT 1)[SAFE_OFFSET(0)] AS page_location
  FROM ga_events
  WHERE event_name = 'session_start' AND channel_group = 'Organic Search'
  GROUP BY 1, 2
),
signups AS (
  SELECT user_pseudo_id, session_id, event_ts AS signup_ts
  FROM ga_events
  WHERE event_name = 'sign_up'
),
organic_scored AS (
  SELECT
    o.user_pseudo_id,
    o.session_id,
    o.search_engine,
    DATE(o.session_ts, 'Asia/Seoul') AS date,
    CONCAT(
      REGEXP_EXTRACT(o.page_location, r'^https?://([^/?#]+)'),
      REGEXP_REPLACE(
        IFNULL(NULLIF(RTRIM(REGEXP_EXTRACT(o.page_location, r'^https?://[^/?#]+([^?#]*)'), '/'), ''), '/'),
        r'^/(blog/post|newsletters)/([0-9]+)/.*$', r'/\1/\2'
      )
    ) AS landing_page,
    LOGICAL_OR(s.session_id = o.session_id) AS same_session_signup,
    LOGICAL_OR(s.signup_ts >= o.session_ts AND s.signup_ts < TIMESTAMP_ADD(o.session_ts, INTERVAL 7 DAY)) AS signup_7d
  FROM organic_sessions o
  LEFT JOIN signups s USING (user_pseudo_id)
  GROUP BY 1, 2, 3, 4, 5
),
ga AS (
  SELECT
    date,
    landing_page,
    COUNT(*) AS ga_organic_sessions,
    COUNTIF(search_engine = 'google') AS ga_google_organic_sessions,
    COUNT(DISTINCT user_pseudo_id) AS ga_organic_users,
    COUNTIF(same_session_signup IS TRUE) AS ga_same_session_signups,
    COUNT(DISTINCT IF(signup_7d IS TRUE, user_pseudo_id, NULL)) AS ga_signup_users_7d
  FROM organic_scored
  GROUP BY 1, 2
)
SELECT
  date,
  landing_page,
  sc.sc_impressions,
  sc.sc_clicks,
  ROUND(SAFE_DIVIDE(sc.sc_clicks, sc.sc_impressions), 4) AS sc_ctr,
  sc.sc_avg_position,
  IFNULL(ga.ga_organic_sessions, 0) AS ga_organic_sessions,
  IFNULL(ga.ga_google_organic_sessions, 0) AS ga_google_organic_sessions,
  IFNULL(ga.ga_organic_users, 0) AS ga_organic_users,
  IFNULL(ga.ga_same_session_signups, 0) AS ga_same_session_signups,
  IFNULL(ga.ga_signup_users_7d, 0) AS ga_signup_users_7d
FROM sc
FULL JOIN ga USING (date, landing_page);
