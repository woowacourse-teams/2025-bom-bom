CREATE TABLE admin_permission
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    member_id  BIGINT      NOT NULL,
    permission VARCHAR(50) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_admin_permission_member_permission (member_id, permission)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
