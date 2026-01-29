-- Order Service: cancels, returns 테이블
--
-- [설계 의도]
-- 취소(Cancel)와 반품(Return)을 분리한 이유:
-- 1. 취소 = 배송 전 주문 취소
-- 2. 반품 = 배송 후 물건 돌려보냄
-- 프로세스가 다르기 때문에 분리

CREATE TABLE cancels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '취소 ID',
    order_id BIGINT NOT NULL COMMENT '주문 ID',
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' COMMENT 'REQUESTED, APPROVED, COMPLETED, REJECTED',
    reason VARCHAR(500) NOT NULL COMMENT '취소 사유',
    requested_by BIGINT COMMENT '요청자 ID (NULL=시스템 자동취소)',
    approved_by BIGINT COMMENT '승인자 ID (NULL=자동승인)',
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '요청일',
    approved_at DATETIME COMMENT '승인일',
    completed_at DATETIME COMMENT '처리완료일',
    
    CONSTRAINT fk_cancels_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='주문 취소 (배송 전)';

CREATE TABLE returns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '반품 ID',
    order_id BIGINT NOT NULL COMMENT '주문 ID',
    order_item_id BIGINT COMMENT '부분반품 시 특정 상품 (NULL=전체반품)',
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' COMMENT 'REQUESTED, APPROVED, RECEIVED, COMPLETED, REJECTED',
    reason VARCHAR(500) NOT NULL COMMENT '반품 사유',
    requested_by BIGINT NOT NULL COMMENT '요청자 (고객)',
    approved_by BIGINT COMMENT '승인자',
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '요청일',
    approved_at DATETIME COMMENT '승인일',
    received_at DATETIME COMMENT '물건 수령일',
    completed_at DATETIME COMMENT '처리완료일',
    
    CONSTRAINT fk_returns_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_returns_order_item FOREIGN KEY (order_item_id) REFERENCES order_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='반품 (배송 후 물건 돌려보냄)';

CREATE INDEX idx_cancels_order ON cancels(order_id);
CREATE INDEX idx_cancels_status ON cancels(status);
CREATE INDEX idx_returns_order ON returns(order_id);
CREATE INDEX idx_returns_status ON returns(status);
