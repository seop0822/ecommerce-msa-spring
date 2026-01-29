-- Product Service: categories 테이블
--
-- [설계 의도]
-- 1. parent_id 자기참조 → 무한 뎁스 카테고리 (전자제품 > 노트북 > 게이밍)
-- 2. depth → 계층 깊이 (조회 최적화용)
-- 3. sort_order → 같은 레벨에서 정렬 순서

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '카테고리 ID',
    name VARCHAR(100) NOT NULL COMMENT '카테고리명',
    parent_id BIGINT COMMENT '상위 카테고리 ID',
    depth INT NOT NULL DEFAULT 0 COMMENT '깊이 (0=최상위)',
    sort_order INT DEFAULT 0 COMMENT '정렬 순서',
    deleted_at DATETIME COMMENT '삭제일 (NULL=활성)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일',
    
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id) 
        REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='상품 카테고리 (계층 구조)';

CREATE INDEX idx_categories_parent ON categories(parent_id);
CREATE INDEX idx_categories_deleted_at ON categories(deleted_at);
