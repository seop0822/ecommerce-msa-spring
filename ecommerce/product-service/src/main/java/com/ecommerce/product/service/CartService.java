package com.ecommerce.product.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.product.domain.Cart;
import com.ecommerce.product.domain.CartItem;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.dto.AddCartRequest;
import com.ecommerce.product.dto.CartItemResponse;
import com.ecommerce.product.repository.CartRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

        private final CartRepository cartRepository;
        private final ProductRepository productRepository;

        /**
         * 장바구니에 상품 추가
         * 1. 상품 존재 여부 확인
         * 2. 장바구니 조회 (없으면 생성)
         * 3. 이미 담긴 상품이면 수량 증가, 아니면 새로 추가
         */
        @Transactional
        public void addItem(Long userId, AddCartRequest request) {
                // 1. 상품 조회 (삭제된 상품 제외)
                Product product = productRepository.findByIdAndDeletedAtIsNull(request.productId())
                                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

                // 2. 장바구니 조회 (없으면 새로 생성해서 반환)
                Cart cart = cartRepository.findByUserId(userId)
                                .orElseGet(() -> cartRepository.save(new Cart(userId)));

                // 3. 장바구니에 동일한 상품이 있는지 확인
                CartItem existingItem = cart.getItems().stream()
                                .filter(item -> item.getProductId().equals(product.getId()))
                                .findFirst()
                                .orElse(null);

                if (existingItem != null) {
                        // 이미 있으면 수량만 증가 (Dirty Checking으로 자동 저장)
                        existingItem.addQuantity(request.quantity());
                } else {
                        // 없으면 새로운 아이템 생성 후 장바구니에 추가
                        CartItem newItem = CartItem.builder()
                                        .productId(product.getId())
                                        .productName(product.getName())
                                        .price(product.getPrice())
                                        .quantity(request.quantity())
                                        .build();
                        cart.addItem(newItem);
                }
        }

        /**
         * 장바구니 목록 조회
         */
        public List<CartItemResponse> getCartItems(Long userId) {
                Cart cart = cartRepository.findByUserId(userId)
                                .orElseThrow(() -> new BusinessException(ErrorCode.CART_NOT_FOUND));

                return cart.getItems().stream()
                                .map(CartItemResponse::from)
                                .collect(Collectors.toList());
        }
}
