package com.ecommerce.product.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.product.facade.RedissonLockStockFacade;

/**
 * 상품 Controller
 * 
 * REST API 엔드포인트:
 * POST /api/products - 상품 등록
 * GET /api/products - 상품 목록
 * GET /api/products/{id} - 상품 상세
 * PUT /api/products/{id} - 상품 수정
 * DELETE /api/products/{id} - 상품 삭제
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final RedissonLockStockFacade redissonLockStockFacade;

    /**
     * 상품 등록
     * TODO: sellerId는 JWT에서 추출 (지금은 임시로 1L)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @Valid @RequestBody ProductRequest request) {

        // SecurityContext에서 userId 추출
        // JwtAuthenticationFilter에서 userId를 Principal로 설정했음
        Long sellerId = (Long) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        ProductResponse response = productService.create(request, sellerId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("상품 등록 완료", response));
    }

    /**
     * 상품 목록 조회 (페이징)
     * 
     * @PageableDefault: 기본 페이지 크기 20, 정렬 없음
     *                   예: /api/products?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> findAll(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ProductResponse> response = productService.findAll(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 상품 검색
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> search(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ProductResponse> response = productService.search(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 상품 상세 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> findById(
            @PathVariable Long id) {

        ProductResponse response = productService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 상품 수정
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response = productService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("상품 수정 완료", response));
    }

    /**
     * 상품 삭제 (소프트 삭제)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("상품 삭제 완료", null));
    }

    /**
     * 재고 차감 (주문 시 Order Service에서 호출 - 분산 락 적용)
     */
    @PutMapping("/{id}/stock/decrease")
    public ResponseEntity<ApiResponse<Void>> decreaseStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {

        // ProductService 대신 Facade(분산 락) 호출
        redissonLockStockFacade.decreaseStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success("재고 차감 완료", null));
    }

    /**
     * 재고 복구 (취소/환불 시 Order Service에서 호출)
     */
    @PutMapping("/{id}/stock/increase")
    public ResponseEntity<ApiResponse<Void>> increaseStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        productService.increaseStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success("재고 복구 완료", null));
    }
}
