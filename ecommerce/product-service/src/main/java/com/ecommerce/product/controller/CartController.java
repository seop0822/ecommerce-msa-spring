package com.ecommerce.product.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.product.dto.AddCartRequest;
import com.ecommerce.product.dto.CartItemResponse;
import com.ecommerce.product.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 장바구니에 상품 담기
     * POST /api/carts/items
     */
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<Void>> addItem(
            @Valid @RequestBody AddCartRequest request) {

        // SecurityContext에서 인증된 사용자 ID(userId) 추출
        // JwtAuthenticationFilter가 토큰을 검증하고 저장해둔 값입니다.
        Long userId = (Long) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        cartService.addItem(userId, request);
        return ResponseEntity.ok(ApiResponse.success("장바구니에 담았습니다.", null));
    }

    /**
     * 내 장바구니 조회
     * GET /api/carts
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> getCart() {

        Long userId = (Long) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        List<CartItemResponse> response = cartService.getCartItems(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
