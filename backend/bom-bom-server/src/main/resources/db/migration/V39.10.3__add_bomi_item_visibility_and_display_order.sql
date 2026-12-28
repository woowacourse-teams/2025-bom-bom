-- 어드민에서 봄이 아이템을 추가하고 공개 여부와 표시 순서를 관리한다.
-- is_visible: FALSE면 회원 꾸미기 목록에 보이지 않고 새로 입을 수 없다. 비공개로 바꿀 때 어드민이 입고 있던 회원을 기본 아이템으로 갈아입힌다.
-- display_order: 같은 슬롯 안에서 보이는 순서(1부터). 새 아이템은 그 슬롯의 맨 뒤 번호를 받는다.
ALTER TABLE bomi_item
    ADD COLUMN is_visible BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN display_order INT NULL;

-- 기존 아이템은 지금 보이는 순서(id 순)를 그대로 유지하도록, 슬롯마다 id가 작은 것부터 1, 2, 3...을 매긴다.
UPDATE bomi_item item
    JOIN (
        SELECT id, ROW_NUMBER() OVER (PARTITION BY slot ORDER BY id) AS display_order
        FROM bomi_item
    ) ordered ON ordered.id = item.id
SET item.display_order = ordered.display_order;

-- 아이템을 추가할 때 순서를 빠뜨리지 않도록 기본값 없이 NOT NULL로 둔다.
ALTER TABLE bomi_item
    MODIFY COLUMN display_order INT NOT NULL;
