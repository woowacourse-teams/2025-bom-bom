-- 회원별 기간 조회는 기존 UNIQUE (member_id, article_id)의 member_id로 좁혀져 충분하다(BOM-1327 리뷰 반영).
-- 최근 연속 읽기 기록은 이제 기록 시작일 전 날짜에만 이 테이블을 조회한다.
-- 큰 테이블이라 continue_reading_daily_result와 파일을 나눠 부분 실패 시 복구 범위를 좁힌다.
-- 인덱스 제거만 하는 메타데이터 변경이라 온라인 DDL로 읽기 기록 INSERT를 막지 않는다.
ALTER TABLE article_read_history
    DROP INDEX idx_article_read_history_member_read_at,
    ALGORITHM = INPLACE,
    LOCK = NONE;
