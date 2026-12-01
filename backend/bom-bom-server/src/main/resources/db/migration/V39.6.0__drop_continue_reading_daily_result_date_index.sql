-- 기록 시작일을 설정값으로 바꿔 요청마다 나가던 MIN(result_date) 조회가 없어졌다(BOM-1327 리뷰 반영).
-- 남은 사용처는 0시 배치의 하루 한 번 보관 기간 삭제뿐이라 인덱스 없이 훑어도 된다.
-- 회원별 조회는 UNIQUE (member_id, result_date)가 처리한다.
-- 인덱스 제거만 하는 메타데이터 변경이라 온라인 DDL로 쓰기를 막지 않는다.
ALTER TABLE continue_reading_daily_result
    DROP INDEX idx_continue_reading_daily_result_date,
    ALGORITHM = INPLACE,
    LOCK = NONE;
