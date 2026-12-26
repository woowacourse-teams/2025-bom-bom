-- 고객에게 노출할 문의 기간(개월). 한 행만 두고 어드민이 값을 수정한다.
CREATE TABLE inquiry_setting
(
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    visible_months INT         NOT NULL,
    created_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO inquiry_setting (visible_months)
VALUES (6);
