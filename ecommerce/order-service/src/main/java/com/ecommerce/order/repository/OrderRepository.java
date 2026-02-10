package com.ecommerce.order.repository;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 주문 Repository
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 사용자의 주문 목록 조회 (최신순)
     */
    List<Order> findByUserIdOrderByOrderedAtDesc(Long userId);

    /**
     * 사용자의 특정 상태 주문 목록 조회
     */
    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);
}
