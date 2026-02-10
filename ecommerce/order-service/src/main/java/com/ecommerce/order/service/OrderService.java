package com.ecommerce.order.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.client.dto.ProductResponse;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.ShippingInfo;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 주문 서비스
 * 
 * 주문 생성, 조회, 상태 변경 등의 비즈니스 로직을 처리합니다.
 * Product Service와 통신하여 상품 정보를 조회하고 재고를 관리합니다.
 * 
 * TODO:
 * - 쿠폰 적용 로직
 * - 동시성 제어 (분산 락)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    /**
     * 주문 생성
     * 
     * 1. 배송 정보 생성
     * 2. 주문 Entity 생성
     * 3. 상품 정보 조회 (Product Service) 및 재고 차감
     * 4. 주문 상품 추가
     * 5. 저장 후 반환
     */
    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        // 1. 배송 정보 생성
        ShippingInfo shippingInfo = ShippingInfo.builder()
                .recipientName(request.shippingInfo().recipientName())
                .recipientPhone(request.shippingInfo().recipientPhone())
                .zipCode(request.shippingInfo().zipCode())
                .address(request.shippingInfo().address())
                .addressDetail(request.shippingInfo().addressDetail())
                .deliveryMessage(request.shippingInfo().deliveryMessage())
                .build();

        // 2. 주문 생성
        Order order = Order.builder()
                .userId(userId)
                .shippingInfo(shippingInfo)
                .couponId(request.couponId())
                .build();

        // 3. 주문 상품 추가 (Product Service에서 상품 정보 조회 및 재고 차감)
        for (OrderItemRequest itemRequest : request.items()) {
            // Product Service에서 상품 정보 조회
            ProductResponse product = productServiceClient.getProduct(itemRequest.productId());

            // 재고 확인
            if (product.stockQuantity() < itemRequest.quantity()) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
            }

            // 재고 차감
            productServiceClient.decreaseStock(itemRequest.productId(), itemRequest.quantity());
            log.info("재고 차감 완료 - productId: {}, quantity: {}", itemRequest.productId(), itemRequest.quantity());

            // 주문 상품 생성 (스냅샷 저장)
            OrderItem orderItem = OrderItem.builder()
                    .productId(product.id())
                    .productName(product.name())
                    .price(product.price())
                    .quantity(itemRequest.quantity())
                    .selectedOptions(itemRequest.selectedOptions())
                    .build();
            order.addOrderItem(orderItem);
        }

        // 4. 저장
        Order savedOrder = orderRepository.save(order);
        log.info("주문 생성 완료 - orderId: {}, userId: {}", savedOrder.getId(), userId);

        return OrderResponse.from(savedOrder);
    }

    /**
     * 주문 단건 조회
     */
    public OrderResponse getOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        // 본인 주문인지 확인
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return OrderResponse.from(order);
    }

    /**
     * 내 주문 목록 조회
     */
    public List<OrderResponse> getMyOrders(Long userId) {
        return orderRepository.findByUserIdOrderByOrderedAtDesc(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    /**
     * 주문 취소
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        // 본인 주문인지 확인
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 취소 가능 여부 확인
        if (!order.isCancellable()) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
        }

        // 취소 신청
        order.changeStatus(OrderStatus.CANCELLATION_REQUESTED);

        return OrderResponse.from(order);
    }
}
