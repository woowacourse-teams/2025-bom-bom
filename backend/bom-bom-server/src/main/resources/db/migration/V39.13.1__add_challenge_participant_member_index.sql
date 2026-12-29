-- 봄이 해금의 회원별 챌린지 참여 수 조회(member_id IN)가 테이블 전체를 읽지 않도록 한다
CREATE INDEX idx_challenge_participant_member ON challenge_participant (member_id);
