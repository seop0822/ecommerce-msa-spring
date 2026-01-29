-- Payment Service: refunds 테이블
--
-- [설계 의도]
-- 1. 부분 환불 지원 → 1개 결제에 여러 환불 가능
-- 2. order_id 직접 저장 → 주문 서비스 조회 최소화
-- 3. status로 환불 승인 프로세스 관리
--    REQUESTED → APPROVED → COMPLETED (또는 REJECTED)

CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '환불 ID',
    payment_id BIGINT NOT NULL COMMENT '결제 ID',
    order_id BIGINT NOT NULL COMMENT '주문 ID',
    amount DECIMAL(12, 2) NOT NULL COMMENT '환불 금액',
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' COMMENT 'REQUESTED, APPROVED, COMPLETED, REJECTED',
    reason VARCHAR(500) COMMENT '환불 사유',
    transaction_id VARCHAR(100) COMMENT 'PG 환불 거래 ID',
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '요청일',
    completed_at DATETIME COMMENT '완료일',
    
    CONSTRAINT fk_refunds_payment FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='환불 정보 (부분환불 지원)';

CREATE INDEX idx_refunds_payment ON refunds(payment_id);
CREATE INDEX idx_refunds_order ON refunds(order_id);
CREATE INDEX idx_refunds_status ON refunds(status);
