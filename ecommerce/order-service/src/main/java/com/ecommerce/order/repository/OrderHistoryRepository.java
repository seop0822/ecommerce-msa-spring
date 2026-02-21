package com.ecommerce.order.repository;

import com.ecommerce.order.domain.OrderHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 주문 이력 Repository
 */
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long> {

    /**
     * 주문의 상태 변경 이력 조회 (시간순)
     */
    List<OrderHistory> findByOrderIdOrderByChangedAtAsc(Long orderId);
}
