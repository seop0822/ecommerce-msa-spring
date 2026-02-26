package com.ecommerce.order.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.order.client.CouponServiceClient;
import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.client.dto.CalculateDiscountRequest;
import com.ecommerce.order.client.dto.CalculateDiscountResponse;
import com.ecommerce.order.client.dto.ProductResponse;
import com.ecommerce.order.domain.*;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.repository.OrderHistoryRepository;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 주문 서비스
 * 
 * 주문 생성, 조회, 상태 변경 등의 비즈니스 로직을 처리합니다.
 * Product Service와 통신하여 상품 정보를 조회하고 재고를 관리합니다.
 * 
 * ⭐ 트랜잭션 전략:
 * - 재고 차감 중 실패 시 → 이미 차감된 재고를 복구 (보상 트랜잭션)
 * - 주문 취소 시 → 재고 복구
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final ProductServiceClient productServiceClient;
    private final CouponServiceClient couponServiceClient;

    /**
     * 주문 생성 (⭐ 보상 트랜잭션 적용)
     * 
     * 1. 배송 정보 생성
     * 2. 주문 Entity 생성
     * 3. 상품 정보 조회 & 재고 차감 (실패 시 보상 트랜잭션)
     * 4. 주문 저장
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

        // 3. 상품 정보 조회 & 재고 차감
        // ⭐ 보상 트랜잭션: 중간에 실패하면 이미 차감한 재고를 복구
        List<StockDeduction> deductedStocks = new ArrayList<>();

        try {
            for (OrderItemRequest itemRequest : request.items()) {
                // Product Service에서 상품 정보 조회
                ProductResponse product = productServiceClient.getProduct(itemRequest.productId());

                // 재고 확인
                if (product.stockQuantity() < itemRequest.quantity()) {
                    throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
                }

                // 재고 차감 (Product Service 측에서 비관적 락 적용됨)
                productServiceClient.decreaseStock(itemRequest.productId(), itemRequest.quantity());
                deductedStocks.add(new StockDeduction(itemRequest.productId(), itemRequest.quantity()));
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
        } catch (Exception e) {
            // ⭐ 보상 트랜잭션: 이미 차감된 재고 복구
            log.warn("주문 생성 중 오류 발생, 재고 복구 시작: {}", e.getMessage());
            compensateStock(deductedStocks);
            throw e; // 원래 예외를 다시 던짐
        }

        // 4. 쿠폰 할인 계산 및 적용
        if (request.couponId() != null) {
            try {
                CalculateDiscountRequest discountRequest = new CalculateDiscountRequest(
                        userId, request.couponId(), order.getTotalAmount());
                CalculateDiscountResponse discountResponse = couponServiceClient.calculateDiscount(userId,
                        discountRequest);

                order.applyDiscount(discountResponse.getDiscountAmount());
                log.info("쿠폰 할인 적용 완료 - couponId: {}, 할인액: {}", request.couponId(),
                        discountResponse.getDiscountAmount());
            } catch (Exception e) {
                // 할인 계산 실패 시 재고 복구 (보상 트랜잭션)
                log.warn("쿠폰 할인 계산 중 오류 발생, 재고 복구 시작: {}", e.getMessage());
                compensateStock(deductedStocks);
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "쿠폰 적용 중 오류가 발생했습니다.");
            }
        }

        // 5. 저장
        Order savedOrder = orderRepository.save(order);

        // 6. 쿠폰 사용 처리 확정
        if (request.couponId() != null) {
            try {
                couponServiceClient.useCoupon(request.couponId(), userId);
                log.info("쿠폰 사용 확정 완료 - couponId: {}", request.couponId());
            } catch (Exception e) {
                // 쿠폰 사용 확정 실패 처리에 대한 보상 트랜잭션(주문취소, 재고복구)이 필요할 수 있음
                // 우선 에러 로깅으로 기록
                log.error("쿠폰 사용 확정 실패! 수동 확인 필요 - couponId: {}, error: {}", request.couponId(), e.getMessage());
            }
        }

        // 7. 주문 이력 기록
        recordHistory(savedOrder.getId(), null, OrderStatus.ORDER_PLACED, "주문 생성", userId);

        log.info("주문 생성 완료 - orderId: {}, userId: {}, 총금액: {}",
                savedOrder.getId(), userId, savedOrder.getFinalAmount());

        return OrderResponse.from(savedOrder);
    }

    /**
     * 주문 단건 조회
     */
    public OrderResponse getOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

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
     * 주문 취소 (⭐ 재고 복구 포함)
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        if (!order.isCancellable()) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
        }

        // 취소 로직 (State Pattern 위임)
        // 현재 상태가 취소 가능 상태인지 확인 후 CancelledState로 변경됨
        OrderStatus previousStatus = order.getState().getStatus();
        order.cancel();

        // 이력 기록 로직은 간단히 원래 상태 -> 취소 승인 상태로 기록
        recordHistory(orderId, previousStatus, OrderStatus.CANCELLATION_APPROVED, "취소 승인", userId);

        // ⭐ 재고 복구
        List<StockDeduction> stocksToRestore = order.getOrderItems().stream()
                .map(item -> new StockDeduction(item.getProductId(), item.getQuantity()))
                .toList();
        compensateStock(stocksToRestore);

        log.info("주문 취소 완료 - orderId: {}, 재고 복구 {}건", orderId, stocksToRestore.size());

        return OrderResponse.from(order);
    }

    /**
     * 부분 취소
     */
    @Transactional
    public OrderResponse partialCancelOrder(OrderPartialCancelRequest request, Long userId) {

        // 1. 주문 조회 및 본인 확인
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "본인의 주문만 취소할 수 있습니다.");
        }

        // 2. 취소할 주문 상품(OrderItem) 라인 찾기
        OrderItem targetItem = order.getOrderItems().stream()
                .filter(item -> item.getId().equals(request.orderItemId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INPUT, "해당 주문 상품을 찾울 수 없습니다."));

        // 3. 해당 상품(targetItem) 취소 수량 반영
        targetItem.cancel(request.cancelQuantity());

        // 4. 취소된 수량만큼 '상품 서비스(ProductServiceClient)' 재고 복구
        List<StockDeduction> stocksToRestore = List.of(
                new StockDeduction(targetItem.getProductId(), request.cancelQuantity()));
        compensateStock(stocksToRestore);
        log.info("부분 취소로 인한 재고 1건 복구 완료 - orderItemId: {}, 수량: {}", targetItem.getId(), request.cancelQuantity());

        // 5. 총 결제 금액 업데이트 (간소화: 할인 무시하고 단가 * 취소수량만큼 빼기)
        BigDecimal cancelAmount = targetItem.getPrice().multiply(BigDecimal.valueOf(request.cancelQuantity()));
        order.subtractTotalAmount(cancelAmount);

        // 이력 기록 추가 (부분 취소 내역)
        recordHistory(order.getId(), order.getState().getStatus(), order.getState().getStatus(),
                "부분 취소 진행: " + request.cancelQuantity() + "개, 대상 아이템: " + targetItem.getId(), userId);

        return OrderResponse.from(order);
    }

    /**
     * ⭐ 보상 트랜잭션 - 재고 복구
     * 
     * 주문 생성 실패 또는 취소 시 차감된 재고를 원복합니다.
     * 개별 상품 복구 실패 시에도 나머지 상품은 계속 복구합니다.
     */
    private void compensateStock(List<StockDeduction> deductedStocks) {
        for (StockDeduction stock : deductedStocks) {
            try {
                productServiceClient.increaseStock(stock.productId(), stock.quantity());
                log.info("재고 복구 완료 - productId: {}, quantity: {}", stock.productId(), stock.quantity());
            } catch (Exception e) {
                // 복구 실패 시 로그만 남기고 계속 진행 (수동 대응 필요)
                log.error("재고 복구 실패! 수동 확인 필요 - productId: {}, quantity: {}, error: {}",
                        stock.productId(), stock.quantity(), e.getMessage());
            }
        }
    }

    /**
     * ⭐ 주문 이력 기록
     */
    private void recordHistory(Long orderId, OrderStatus previousStatus,
            OrderStatus newStatus, String reason, Long userId) {
        OrderHistory history = OrderHistory.builder()
                .orderId(orderId)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .reason(reason)
                .changedBy(userId)
                .build();
        orderHistoryRepository.save(history);
    }

    /**
     * 재고 차감 내역 기록 (보상 트랜잭션용)
     */
    private record StockDeduction(Long productId, Integer quantity) {
    }
}
