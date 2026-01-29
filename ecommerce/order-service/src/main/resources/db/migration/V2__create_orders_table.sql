-- Order Service: orders, order_items 테이블
--
-- [설계 의도]
-- 1. order_items에 product_name, product_price 저장 = 스냅샷
--    → 상품 정보가 바뀌어도 주문 당시 정보 유지
-- 2. product_id는 FK 아님 (다른 DB)
--    → 왜 필요? "이 상품 다시 주문", 상품 페이지 링크, 판매 통계
-- 3. final_amount = total - discount + shipping
-- 4. refunded_amount → 부분 환불 누적액

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '주문 ID',
    order_number VARCHAR(50) NOT NULL COMMENT '주문번호 (사용자에게 보여주는 용도)',
    user_id BIGINT NOT NULL COMMENT '주문자 ID',
    status VARCHAR(30) NOT NULL DEFAULT 'ORDER_PLACED' COMMENT '주문 상태',
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '상품 총액',
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '할인 금액',
    shipping_fee DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '배송비',
    final_amount DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '최종 결제 금액',
    refunded_amount DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '환불 금액 (부분환불 누적)',
    coupon_id BIGINT COMMENT '사용 쿠폰 ID',
    recipient_name VARCHAR(100) NOT NULL COMMENT '수령인',
    recipient_phone VARCHAR(20) NOT NULL COMMENT '수령인 연락처',
    postal_code VARCHAR(10) COMMENT '우편번호',
    address VARCHAR(200) NOT NULL COMMENT '주소',
    address_detail VARCHAR(200) COMMENT '상세 주소',
    delivery_memo TEXT COMMENT '배송 메모',
    ordered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '주문일',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일',
    
    CONSTRAINT uk_orders_number UNIQUE (order_number),
    CONSTRAINT fk_orders_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='주문';

-- [설계 의도]
-- product_id가 있는 이유:
-- 1. "이 상품 다시 주문" 기능
-- 2. 상품 상세 페이지 링크
-- 3. "이 상품 몇 개 팔렸나" 통계
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '주문상품 ID',
    order_id BIGINT NOT NULL COMMENT '주문 ID',
    product_id BIGINT NOT NULL COMMENT '상품 ID (재주문, 링크, 통계용)',
    product_name VARCHAR(200) NOT NULL COMMENT '상품명 (스냅샷)',
    product_price DECIMAL(12, 2) NOT NULL COMMENT '가격 (스냅샷)',
    quantity INT NOT NULL COMMENT '수량',
    selected_options JSON COMMENT '선택 옵션 (스냅샷)',
    subtotal DECIMAL(12, 2) NOT NULL COMMENT '소계 (price × quantity)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일',
    
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='주문 상품 (스냅샷 + 원본 참조)';

CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_ordered_at ON orders(ordered_at DESC);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);
