-- member 테이블에 서비스 언어 컬럼 추가. 기존 회원은 한국어(KO)로 채운다.
ALTER TABLE member
    ADD COLUMN preferred_locale VARCHAR(10) NOT NULL DEFAULT 'KO';
