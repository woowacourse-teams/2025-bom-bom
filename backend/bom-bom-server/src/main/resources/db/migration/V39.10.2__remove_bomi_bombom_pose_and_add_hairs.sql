-- 봄이 포즈를 서있기(STANDING) 하나로 줄이고 기본 헤어를 정리한다(BOM-1358).
-- 봄봄 보기(BOMBOM) 포즈를 없앤다. 이 포즈로 저장한 회원은 서있기로 옮기고, 포즈 이미지는 지운다.
-- BomiPose에서 BOMBOM을 지워 서버가 이 값을 읽지 못하므로, 두 표 모두 BOMBOM 행이 남으면 안 된다.
UPDATE bomi SET pose = 'STANDING', updated_at = NOW(6) WHERE pose = 'BOMBOM';
DELETE FROM bomi_item_image WHERE pose = 'BOMBOM';

-- 기본 헤어가 남녀 2개씩으로 늘어 기존 헤어 이름에 번호를 붙인다.
UPDATE bomi_item SET name = '여자 기본 헤어 1', updated_at = NOW(6) WHERE id = 1;
UPDATE bomi_item SET name = '남자 기본 헤어 1', updated_at = NOW(6) WHERE id = 2;

-- 남자 기본 헤어 1의 이미지를 고친다. 브라우저 캐시 때문에 같은 이름으로 덮어쓰지 않고 새 이름으로 올렸다.
UPDATE bomi_item_image
SET image_url = 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-male-1.avif',
    updated_at = NOW(6)
WHERE item_id = 2 AND pose = 'STANDING' AND z_index = 50;

INSERT INTO bomi_item (id, name, slot, is_basic, is_default, created_at, updated_at) VALUES
    (11, '남자 기본 헤어 2', 'HAIR', TRUE, FALSE, NOW(6), NOW(6)),
    (12, '여자 기본 헤어 2', 'HAIR', TRUE, FALSE, NOW(6), NOW(6));

-- z_index 기준: 뒷머리 5, 신발 10, 하의 20, 상의 몸통 30, 상의 소매 40, 등 45, 헤어 50, 표정 60(깜빡임 61), 목 70, 머리 80
-- 뒷머리는 긴 머리에서 옷 뒤로 내려오는 부분이라 가장 아래(신발 10보다 아래)에 깐다.
INSERT INTO bomi_item_image (item_id, pose, role, image_url, z_index, created_at, updated_at) VALUES
    (11, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-male-2.avif', 50, NOW(6), NOW(6)),
    (12, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female-2-back.avif', 5, NOW(6), NOW(6)),
    (12, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female-2.avif', 50, NOW(6), NOW(6));
