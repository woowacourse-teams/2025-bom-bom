-- 봄이 포즈를 서있기(STANDING) 하나로 줄이고, 맨몸 레이어를 분리하고, 기본 헤어를 정리한다(BOM-1358).

-- 1. 봄봄 보기(BOMBOM) 포즈를 없앤다. 이 포즈로 저장한 회원은 서있기로 옮기고, 포즈 이미지는 지운다.
-- BomiPose에서 BOMBOM을 지워 서버가 이 값을 읽지 못하므로, 두 표 모두 BOMBOM 행이 남으면 안 된다.
UPDATE bomi SET pose = 'STANDING', updated_at = NOW(6) WHERE pose = 'BOMBOM';
DELETE FROM bomi_item_image WHERE pose = 'BOMBOM';

-- 2. 맨몸(BODY)을 추가한다. 지금까지 헤어가 얼굴을, 소매가 손을, 하의·신발이 다리를 함께 그려
-- 반바지·치마·반팔처럼 몸이 드러나는 옷을 만들 수 없었다. 피부는 모두 맨몸 한 장에 두고,
-- 아이템은 천과 소품만 그린다. 맨몸은 착용 슬롯이 아니라 모든 봄이 맨 아래에 항상 깔린다.
INSERT INTO bomi_item (id, name, slot, is_basic, is_default, created_at, updated_at) VALUES
    (13, '기본 맨몸', 'BODY', TRUE, TRUE, NOW(6), NOW(6));

-- 3. 기본 헤어를 남녀 2개씩으로 늘린다. 카탈로그는 id 순으로 보이므로 남자 1·2(id 1·2), 여자 1·2(id 11·12) 순서가 되게 id를 다시 배정한다.
-- 기존 id 1(여자 헤어)은 남자 헤어 1, id 2(남자 헤어)는 남자 헤어 2가 되고, 여자 헤어 1은 id 11로 옮긴다.
-- 기본 헤어는 지금처럼 여자 헤어 1이다.
UPDATE bomi_item SET name = '남자 기본 헤어 1', is_default = FALSE, updated_at = NOW(6) WHERE id = 1;
UPDATE bomi_item SET name = '남자 기본 헤어 2', updated_at = NOW(6) WHERE id = 2;

INSERT INTO bomi_item (id, name, slot, is_basic, is_default, created_at, updated_at) VALUES
    (11, '여자 기본 헤어 1', 'HAIR', TRUE, TRUE, NOW(6), NOW(6)),
    (12, '여자 기본 헤어 2', 'HAIR', TRUE, FALSE, NOW(6), NOW(6));

-- 저장한 봄이가 고른 헤어가 그대로 보이도록 옮긴다. 한 문장으로 바꿔야 1→11, 2→1이 서로 섞이지 않는다.
UPDATE bomi
SET hair_item_id = CASE hair_item_id WHEN 1 THEN 11 WHEN 2 THEN 1 END,
    updated_at = NOW(6)
WHERE hair_item_id IN (1, 2);

-- 4. 피부를 뺀 새 이미지로 바꾼다. 브라우저 캐시 때문에 같은 이름으로 덮어쓰지 않고 새 이름(-v2)으로 올렸다.
UPDATE bomi_item_image
SET image_url = CASE
        WHEN item_id = 1 THEN 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-male-1-v2.avif'
        WHEN item_id = 2 THEN 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-male-2-v2.avif'
        WHEN item_id = 5 AND z_index = 30 THEN 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater-v2.avif'
        WHEN item_id = 5 AND z_index = 40 THEN 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater-sleeve-standing-v2.avif'
        WHEN item_id = 6 THEN 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/bottom-basic-pants-v2.avif'
        WHEN item_id = 7 THEN 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/shoes-basic-v2.avif'
    END,
    updated_at = NOW(6)
WHERE pose = 'STANDING'
  AND role = 'BASE'
  AND ((item_id = 1 AND z_index = 50)
    OR (item_id = 2 AND z_index = 50)
    OR (item_id = 5 AND z_index IN (30, 40))
    OR (item_id = 6 AND z_index = 20)
    OR (item_id = 7 AND z_index = 10));

-- z_index 기준: 뒷머리 5, 맨몸 7, 신발 10, 하의 20, 상의 몸통 30, 상의 소매 40, 등 45, 헤어 50, 표정 60(깜빡임 61), 목 70, 머리 80
-- 뒷머리는 긴 머리에서 몸 뒤로 내려오는 부분이라 맨몸보다 아래에 깐다.
INSERT INTO bomi_item_image (item_id, pose, role, image_url, z_index, created_at, updated_at) VALUES
    (13, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/body-base.avif', 7, NOW(6), NOW(6)),
    (11, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female-1-v2.avif', 50, NOW(6), NOW(6)),
    (12, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female-2-back.avif', 5, NOW(6), NOW(6)),
    (12, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female-2-v3.avif', 50, NOW(6), NOW(6));

-- 5. 기본 옷과 신발을 추가한다. 모두 기본 지급(is_basic)이고 기본 착용(is_default)은 기존 스웨터·팬츠·구두 그대로다.
-- 상의는 몸통(30)과 소매(40) 두 장으로 나눈다. 꾸미기 화면에는 id 순으로 보인다.
INSERT INTO bomi_item (id, name, slot, is_basic, is_default, created_at, updated_at) VALUES
    (14, '줄무늬 티', 'TOP', TRUE, FALSE, NOW(6), NOW(6)),
    (15, '후드티', 'TOP', TRUE, FALSE, NOW(6), NOW(6)),
    (16, '하프집업', 'TOP', TRUE, FALSE, NOW(6), NOW(6)),
    (17, '베이지 반바지', 'BOTTOM', TRUE, FALSE, NOW(6), NOW(6)),
    (18, '청바지', 'BOTTOM', TRUE, FALSE, NOW(6), NOW(6)),
    (19, '조거팬츠', 'BOTTOM', TRUE, FALSE, NOW(6), NOW(6)),
    (20, '초록 운동화', 'SHOES', TRUE, FALSE, NOW(6), NOW(6));

INSERT INTO bomi_item_image (item_id, pose, role, image_url, z_index, created_at, updated_at) VALUES
    (14, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-green-stripe.avif', 30, NOW(6), NOW(6)),
    (14, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-green-stripe-sleeve.avif', 40, NOW(6), NOW(6)),
    (15, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-orange-hoodie.avif', 30, NOW(6), NOW(6)),
    (15, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-orange-hoodie-sleeve.avif', 40, NOW(6), NOW(6)),
    (16, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-half-zip-knit.avif', 30, NOW(6), NOW(6)),
    (16, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-half-zip-knit-sleeve.avif', 40, NOW(6), NOW(6)),
    (17, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/bottom-beige-shorts.avif', 20, NOW(6), NOW(6)),
    (18, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/bottom-rollup-jeans.avif', 20, NOW(6), NOW(6)),
    (19, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/bottom-jogger-pants.avif', 20, NOW(6), NOW(6)),
    (20, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/shoes-green-sneakers.avif', 10, NOW(6), NOW(6));
