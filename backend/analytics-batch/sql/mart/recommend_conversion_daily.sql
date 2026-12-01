-- 가입 직후 추천 뉴스레터 "구독" 클릭 → 실제 구독 전환 (날짜별 · 뉴스레터별, KST).
-- 원본: mart.signup_recommend_conversion (고치지 않고 그 위에 집계만 한다).
--
-- 원본 뷰의 정의
--   클릭: GA4 이벤트 "추천 뉴스레터 구독 클릭"(event_category = SignupSource), 회원×뉴스레터 첫 클릭 한 번
--   전환: 클릭 뒤에 그 회원에게 그 뉴스레터 메일이 처음 도착함(core.article.arrived_date_time >= clicked_at)
--         즉 "구독 신청 완료"가 아니라 "첫 메일 수신"을 전환으로 본다.
--
-- 칸
--   clicks              회원×뉴스레터 클릭 수 (같은 회원이 같은 뉴스레터를 여러 번 눌러도 1)
--   conversions         그중 첫 메일이 도착한 수
--   conversion_rate     conversions / clicks
--   clicks_7d_elapsed   클릭 후 7일이 지난 클릭 수 (발송 주기가 주 1회인 뉴스레터도 메일이 올 시간이 있었던 클릭)
--   conversions_7d      그중 7일 안에 첫 메일이 온 수 → conversion_rate_7d 가 기간 간 비교에 공정하다
--
-- 한계
--   * GA4는 웹만 있고 2026-11-23부터 센다. 앱(WebView)에서의 클릭은 user_id가 없어 빠진다.
--   * GA4 내보내기가 하루 늦어 어제 클릭은 다음 날 들어온다.
--   * 최근 클릭은 메일이 아직 안 와서 전환율이 낮게 보인다. 비교는 conversion_rate_7d로 한다.
CREATE OR REPLACE VIEW `bombom-analytics.mart.recommend_conversion_daily` AS
SELECT
  DATE(clicked_at) AS click_date,
  newsletter_id,
  newsletter_name,
  COUNT(*) AS clicks,
  COUNT(DISTINCT member_id) AS clicked_members,
  COUNTIF(converted) AS conversions,
  ROUND(SAFE_DIVIDE(COUNTIF(converted), COUNT(*)), 4) AS conversion_rate,
  COUNTIF(DATE(clicked_at) <= DATE_SUB(CURRENT_DATE('Asia/Seoul'), INTERVAL 7 DAY)) AS clicks_7d_elapsed,
  COUNTIF(
    DATE(clicked_at) <= DATE_SUB(CURRENT_DATE('Asia/Seoul'), INTERVAL 7 DAY)
    AND converted AND minutes_to_first_article <= 7 * 24 * 60
  ) AS conversions_7d,
  ROUND(SAFE_DIVIDE(
    COUNTIF(
      DATE(clicked_at) <= DATE_SUB(CURRENT_DATE('Asia/Seoul'), INTERVAL 7 DAY)
      AND converted AND minutes_to_first_article <= 7 * 24 * 60
    ),
    COUNTIF(DATE(clicked_at) <= DATE_SUB(CURRENT_DATE('Asia/Seoul'), INTERVAL 7 DAY))
  ), 4) AS conversion_rate_7d,
  APPROX_QUANTILES(IF(converted, minutes_to_first_article, NULL), 2)[OFFSET(1)] AS median_minutes_to_first_article
FROM `bombom-analytics.mart.signup_recommend_conversion`
WHERE newsletter_id IS NOT NULL
GROUP BY 1, 2, 3
