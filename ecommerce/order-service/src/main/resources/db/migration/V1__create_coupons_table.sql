-- Order Service: coupons, user_coupons 테이블

CREATE TABLE coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '쿠폰 ID',
    name VARCHAR(100) NOT NULL COMMENT '쿠폰명',
    code VARCHAR(50) COMMENT '쿠폰 코드',
    type VARCHAR(20) NOT NULL COMMENT 'FIXED(정액), PERCENTAGE(정률)',
    value DECIMAL(12, 2) NOT NULL COMMENT '할인값',
    max_discount DECIMAL(12, 2) COMMENT '최대 할인 금액',
    min_order_amount DECIMAL(12, 2) COMMENT '최소 주문 금액',
    start_date DATETIME COMMENT '시작일',
    end_date DATETIME COMMENT '종료일',
    total_quantity INT COMMENT '총 발급 수량',
    used_quantity INT NOT NULL DEFAULT 0 COMMENT '사용 수량',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, INACTIVE, EXPIRED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일',
    
    CONSTRAINT uk_coupons_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='쿠폰 마스터';

CREATE TABLE user_coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '발급 ID',
    user_id BIGINT NOT NULL COMMENT '회원 ID',
    coupon_id BIGINT NOT NULL COMMENT '쿠폰 ID',
    is_used BOOLEAN NOT NULL DEFAULT FALSE COMMENT '사용 여부',
    used_at DATETIME COMMENT '사용일',
    issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '발급일',
    expired_at DATETIME COMMENT '만료일',
    
    CONSTRAINT fk_user_coupons_coupon FOREIGN KEY (coupon_id) 
        REFERENCES coupons(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='회원 보유 쿠폰';

CREATE INDEX idx_coupons_status ON coupons(status);
CREATE INDEX idx_user_coupons_user ON user_coupons(user_id);
CREATE INDEX idx_user_coupons_is_used ON user_coupons(is_used);
