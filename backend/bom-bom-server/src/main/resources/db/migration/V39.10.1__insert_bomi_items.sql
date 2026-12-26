-- 봄이 초기 아이템(BOM-1358). 이미지는 S3 bombom-bomi 버킷의 items/ 아래에 있다.
-- 이미지를 고칠 때는 같은 이름으로 덮어쓰지 않고 새 이름으로 올린 뒤 image_url을 바꾼다(브라우저 캐시 때문).
INSERT INTO bomi_item (id, name, slot, is_basic, is_default, created_at, updated_at) VALUES
    (1, '여자 기본 헤어', 'HAIR', TRUE, TRUE, NOW(6), NOW(6)),
    (2, '남자 기본 헤어', 'HAIR', TRUE, FALSE, NOW(6), NOW(6)),
    (3, '기본 미소', 'FACE', TRUE, TRUE, NOW(6), NOW(6)),
    (4, '윙크', 'FACE', TRUE, FALSE, NOW(6), NOW(6)),
    (5, '기본 연두 스웨터', 'TOP', TRUE, TRUE, NOW(6), NOW(6)),
    (6, '기본 브라운 팬츠', 'BOTTOM', TRUE, TRUE, NOW(6), NOW(6)),
    (7, '기본 브라운 구두', 'SHOES', TRUE, TRUE, NOW(6), NOW(6)),
    (8, 'VIP 머리띠', 'HEAD', FALSE, FALSE, NOW(6), NOW(6)),
    (9, '다독왕 메달', 'NECK', FALSE, FALSE, NOW(6), NOW(6)),
    (10, '망토', 'BACK', FALSE, FALSE, NOW(6), NOW(6));

-- z_index 기준: 신발 10, 하의 20, 상의 몸통 30, (핸드폰 35, 클라이언트 고정), 상의 소매 40, 등 45, 헤어 50, 표정 60, 목 70, 머리 80
-- 깜빡임(BLINK)은 표정 바로 위(61)에 두고, 클라이언트가 몇 초마다 잠깐 보여 준다. 윙크는 이미 한쪽 눈을 감고 있어 깜빡이지 않는다.
INSERT INTO bomi_item_image (item_id, pose, role, image_url, z_index, created_at, updated_at) VALUES
    (1, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female.avif', 50, NOW(6), NOW(6)),
    (1, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-female.avif', 50, NOW(6), NOW(6)),
    (2, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-male.avif', 50, NOW(6), NOW(6)),
    (2, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/hair-basic-male.avif', 50, NOW(6), NOW(6)),
    (3, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/face-smile.avif', 60, NOW(6), NOW(6)),
    (3, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/face-smile.avif', 60, NOW(6), NOW(6)),
    (4, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/face-wink.avif', 60, NOW(6), NOW(6)),
    (4, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/face-wink.avif', 60, NOW(6), NOW(6)),
    (5, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater.avif', 30, NOW(6), NOW(6)),
    (5, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater-sleeve-standing.avif', 40, NOW(6), NOW(6)),
    (5, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater.avif', 30, NOW(6), NOW(6)),
    (5, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater-sleeve-bombom.avif', 40, NOW(6), NOW(6)),
    (6, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/bottom-basic-pants.avif', 20, NOW(6), NOW(6)),
    (6, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/bottom-basic-pants.avif', 20, NOW(6), NOW(6)),
    (7, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/shoes-basic.avif', 10, NOW(6), NOW(6)),
    (7, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/shoes-basic.avif', 10, NOW(6), NOW(6)),
    (8, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/accessory-headband.avif', 80, NOW(6), NOW(6)),
    (8, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/accessory-headband.avif', 80, NOW(6), NOW(6)),
    (9, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/accessory-medal.avif', 70, NOW(6), NOW(6)),
    (9, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/accessory-medal.avif', 70, NOW(6), NOW(6)),
    (10, 'STANDING', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/accessory-cape-standing.avif', 45, NOW(6), NOW(6)),
    (10, 'BOMBOM', 'BASE', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/accessory-cape-bombom.avif', 45, NOW(6), NOW(6)),
    (3, 'STANDING', 'BLINK', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/face-smile-blink.avif', 61, NOW(6), NOW(6)),
    (3, 'BOMBOM', 'BLINK', 'https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/face-smile-blink.avif', 61, NOW(6), NOW(6));
