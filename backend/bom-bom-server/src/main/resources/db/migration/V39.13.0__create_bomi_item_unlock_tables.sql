CREATE TABLE bomi_item_unlock_condition (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL,
    threshold INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bomi_item_unlock_condition_item (item_id),
    KEY idx_bomi_item_unlock_condition_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bomi_item_unlock (
    id BIGINT NOT NULL AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bomi_item_unlock_member_item (member_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 기존 보유는 새 아이템으로 보이지 않도록 이미 인지한 것으로 둔다
ALTER TABLE bomi_item_ownership ADD COLUMN acknowledged_at DATETIME(6) NULL;
UPDATE bomi_item_ownership SET acknowledged_at = NOW(6);
