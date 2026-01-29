-- Payment Service: payments 테이블
--
-- [설계 의도]
-- 1. order_id UNIQUE → 주문당 1개 결제만 (중복 결제 방지)
-- 2. pg_response JSON → PG사 원본 응답 저장 (디버깅, 증빙용)
-- 3. transaction_id → PG사에서 발급한 거래 ID (환불 시 필요)

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '결제 ID',
    order_id BIGINT NOT NULL COMMENT '주문 ID',
    transaction_id VARCHAR(100) COMMENT 'PG 거래 ID',
    method VARCHAR(20) NOT NULL COMMENT 'CARD, BANK, KAKAO, TOSS',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, COMPLETED, FAILED, CANCELLED',
    amount DECIMAL(12, 2) NOT NULL COMMENT '결제 금액',
    pg_provider VARCHAR(100) COMMENT 'PG사',
    pg_response JSON COMMENT 'PG 응답 원본 (디버깅용)',
    paid_at DATETIME COMMENT '결제 완료일',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일',
    
    CONSTRAINT uk_payments_order UNIQUE (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='결제 정보';

CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_transaction ON payments(transaction_id);
