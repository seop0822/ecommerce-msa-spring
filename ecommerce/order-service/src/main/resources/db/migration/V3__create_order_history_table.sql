-- Order Service: order_history 테이블
--
-- [설계 의도]
-- 주문 상태 변경 이력을 모두 기록
-- - 고객 문의 시 "언제 배송 시작됐나요?" 확인 가능
-- - 분쟁 발생 시 증빙 자료로 활용
-- - from_status → to_status로 상태 전이 추적

CREATE TABLE order_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '이력 ID',
    order_id BIGINT NOT NULL COMMENT '주문 ID',
    from_status VARCHAR(30) COMMENT '이전 상태 (최초 생성 시 NULL)',
    to_status VARCHAR(30) NOT NULL COMMENT '변경 상태',
    changed_by VARCHAR(50) COMMENT 'USER, ADMIN, SYSTEM',
    reason VARCHAR(500) COMMENT '변경 사유 (취소/환불 시 필수)',
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '변경일',
    
    CONSTRAINT fk_order_history_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='주문 상태 변경 이력';

CREATE INDEX idx_order_history_order ON order_history(order_id);
