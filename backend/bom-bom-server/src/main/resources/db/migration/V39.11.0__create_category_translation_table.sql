CREATE TABLE category_translation (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    language VARCHAR(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    name VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_category_translation_category_language UNIQUE (category_id, language),
    CONSTRAINT fk_category_translation_category
        FOREIGN KEY (category_id) REFERENCES category (id) ON DELETE CASCADE
);

INSERT INTO category_translation (category_id, language, name)
SELECT c.id, 'en', labels.en
FROM category c
JOIN (
    SELECT '경제/재테크' AS ko, 'Economy/Finance' AS en
    UNION ALL SELECT '비즈/재테크' AS ko, 'Business/Finance' AS en
    UNION ALL SELECT '비즈/산업' AS ko, 'Business/Industry' AS en
    UNION ALL SELECT '창업/스타트업' AS ko, 'Startups' AS en
    UNION ALL SELECT '트렌드/라이프' AS ko, 'Trends/Lifestyle' AS en
    UNION ALL SELECT '리빙/인테리어' AS ko, 'Living/Interior' AS en
    UNION ALL SELECT '취미/자기개발' AS ko, 'Hobbies/Self-growth' AS en
    UNION ALL SELECT 'IT/테크' AS ko, 'IT/Tech' AS en
    UNION ALL SELECT 'AI' AS ko, 'AI' AS en
    UNION ALL SELECT '경제' AS ko, 'Economy' AS en
    UNION ALL SELECT '트렌드' AS ko, 'Trends' AS en
    UNION ALL SELECT '사회' AS ko, 'Society' AS en
    UNION ALL SELECT '기타' AS ko, 'Other' AS en
    UNION ALL SELECT '과학/환경' AS ko, 'Science/Environment' AS en
    UNION ALL SELECT '시사/사회' AS ko, 'News/Society' AS en
    UNION ALL SELECT '문화/예술' AS ko, 'Culture/Arts' AS en
    UNION ALL SELECT '지역/여행' AS ko, 'Local/Travel' AS en
    UNION ALL SELECT '푸드' AS ko, 'Food' AS en
    UNION ALL SELECT '종합' AS ko, 'General' AS en
    UNION ALL SELECT '테크' AS ko, 'Tech' AS en
) labels ON labels.ko = c.name;
