-- 분석 배치 읽기 전용 계정에 아직 주지 않은 권한 (운영 MySQL, 관리자 계정으로 실행).
-- 열 목록은 core.py의 TableSpec과 같아야 한다(tests/test_adapters_sql.py가 대조한다).
-- 세 구역은 서로 독립이라 따로 실행해도 된다. 권한을 준 뒤에 Lambda의 TABLES에 이름을 넣는다.
-- 반대 순서로 하면 그 테이블이 실패하고 배치 알람이 울린다(다른 테이블은 계속 옮긴다).

-- ---------------------------------------------------------------------------
-- 구역 1. 랭킹 탭 주간 리그 (새로 추가한 5개)
--   TABLES에 추가: league_week,league_group,league_member,member_league,league_demotion_notification
--   league_demotion_notification.last_error 는 주지 않는다.
-- ---------------------------------------------------------------------------
GRANT SELECT (id, start_date, opened_at, settled_at)
  ON bombom.league_week TO 'analytics_ro'@'10.0.%';
GRANT SELECT (id, week_id, tier, group_no)
  ON bombom.league_group TO 'analytics_ro'@'10.0.%';
GRANT SELECT (id, week_id, member_id, group_id, score, read_count, daily_read_counts, visit_mask, reached_at, final_rank, result, result_checked_at, created_at, updated_at)
  ON bombom.league_member TO 'analytics_ro'@'10.0.%';
GRANT SELECT (id, member_id, tier, idle_weeks, keep_weeks, created_at, updated_at)
  ON bombom.member_league TO 'analytics_ro'@'10.0.%';
GRANT SELECT (id, week_id, member_id, tier, status, attempts, created_at, updated_at)
  ON bombom.league_demotion_notification TO 'analytics_ro'@'10.0.%';

-- ---------------------------------------------------------------------------
-- 구역 2. 연속 읽기 (먼저 준비해 두고 기다리던 3개, mart.streak_daily용)
--   TABLES에 추가: continue_reading_daily_result,continue_reading_shield_history,continue_reading_realtime
-- ---------------------------------------------------------------------------
GRANT SELECT (id, member_id, result_date, result, created_at)
  ON bombom.continue_reading_daily_result TO 'analytics_ro'@'10.0.%';
GRANT SELECT (id, member_id, type, reason, event_date, quantity, created_at)
  ON bombom.continue_reading_shield_history TO 'analytics_ro'@'10.0.%';
GRANT SELECT (id, member_id, day_count, max_day_count, updated_at)
  ON bombom.continue_reading_realtime TO 'analytics_ro'@'10.0.%';

-- ---------------------------------------------------------------------------
-- 구역 3. 뉴스레터 순위 이력 (mart.newsletter_app_ranking_daily용)
--   TABLES에 추가: newsletter_ranking
--   서버가 최근 이틀치만 남기므로 시작한 날의 하루 전부터 쌓인다. 늦게 시작한 만큼의 날짜는 되살릴 수 없다.
-- ---------------------------------------------------------------------------
GRANT SELECT (id, ranked_date, sort_type, age_group, newsletter_id, rank_order, created_at)
  ON bombom.newsletter_ranking TO 'analytics_ro'@'10.0.%';

-- 확인
-- SHOW GRANTS FOR 'analytics_ro'@'10.0.%';
