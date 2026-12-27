-- 봄이 아이템 카탈로그. 헤어·표정·옷·악세서리를 모두 아이템으로 관리해 배포 없이 추가한다.
CREATE TABLE bomi_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    slot VARCHAR(20) NOT NULL,
    is_basic BOOLEAN NOT NULL,
    is_default BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 아이템의 포즈별 레이어 이미지. 한 아이템이 여러 높이(z_index)에 끼면 같은 포즈에 행이 여러 개다(예: 상의 몸통·소매).
-- role: BASE는 항상 겹치는 이미지, BLINK는 눈 깜빡임 순간에만 잠깐 보이는 이미지(표정 아이템).
CREATE TABLE bomi_item_image (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    pose VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    z_index INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bomi_item_image_item_pose_z (item_id, pose, z_index)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 회원이 저장한 봄이. 저장한 적 없는 회원은 행이 없고 카탈로그의 기본 아이템으로 보여 준다.
CREATE TABLE bomi (
    id BIGINT NOT NULL AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    pose VARCHAR(20) NOT NULL,
    hair_item_id BIGINT NOT NULL,
    face_item_id BIGINT NOT NULL,
    top_item_id BIGINT NOT NULL,
    bottom_item_id BIGINT NOT NULL,
    shoes_item_id BIGINT NOT NULL,
    head_item_id BIGINT NULL,
    neck_item_id BIGINT NULL,
    back_item_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bomi_member_id (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 회원이 받은 아이템. 기본 아이템(is_basic)은 모든 회원이 가진 것으로 보고 여기에 넣지 않는다.
CREATE TABLE bomi_item_ownership (
    id BIGINT NOT NULL AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bomi_item_ownership_member_item (member_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
