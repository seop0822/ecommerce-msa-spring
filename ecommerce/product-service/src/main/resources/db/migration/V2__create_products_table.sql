-- Product Service: products 테이블
--
-- [설계 의도]
-- 1. options (JSON) → 색상, 사이즈 등 무한 뎁스 옵션
--    예: {"색상": {"네이비": {"사이즈": {"M": 10, "L": 5}}}}
-- 2. version → 재고 차감 시 낙관적 락 (동시 주문 시 재고 꼬임 방지)
--    ※ 학습 목적으로 포함, 실무에서는 Redis 분산 락도 함께 사용
-- 3. sales_count → 판매순 정렬용 (비정규화, 매번 COUNT 안 하려고)
-- 4. deleted_at → Soft Delete

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '상품 ID',
    category_id BIGINT COMMENT '카테고리 ID',
    name VARCHAR(200) NOT NULL COMMENT '상품명',
    description TEXT COMMENT '상품 설명',
    price DECIMAL(12, 2) NOT NULL COMMENT '판매가',
    stock_quantity INT NOT NULL DEFAULT 0 COMMENT '재고 수량',
    options JSON COMMENT '상품 옵션 (무한 뎁스)',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, INACTIVE, SOLD_OUT',
    image_url VARCHAR(500) COMMENT '이미지 URL',
    view_count INT NOT NULL DEFAULT 0 COMMENT '조회수',
    sales_count INT NOT NULL DEFAULT 0 COMMENT '판매량 (비정규화)',
    version BIGINT NOT NULL DEFAULT 0 COMMENT '낙관적 락 버전',
    deleted_at DATETIME COMMENT '삭제일 (NULL=활성)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일',
    
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) 
        REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='상품 정보';

CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_deleted_at ON products(deleted_at);
CREATE INDEX idx_products_price ON products(price);
