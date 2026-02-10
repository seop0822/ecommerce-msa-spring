package com.ecommerce.order.client;

import com.ecommerce.order.client.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Product Service와 통신하는 Feign Client
 * 
 * product-service의 API를 호출합니다.
 * - 상품 조회: GET /api/products/{id}
 * - 재고 차감: PUT /api/products/{id}/stock/decrease
 * - 재고 복구: PUT /api/products/{id}/stock/increase
 */
@FeignClient(name = "product-service", url = "${feign.product-service.url:http://localhost:8082}")
public interface ProductServiceClient {

    /**
     * 상품 단건 조회
     */
    @GetMapping("/api/products/{productId}")
    ProductResponse getProduct(@PathVariable("productId") Long productId);

    /**
     * 재고 차감
     * 
     * @param productId 상품 ID
     * @param quantity  차감할 수량
     */
    @PutMapping("/api/products/{productId}/stock/decrease")
    void decreaseStock(@PathVariable("productId") Long productId,
            @RequestParam("quantity") Integer quantity);

    /**
     * 재고 복구 (취소/환불 시)
     * 
     * @param productId 상품 ID
     * @param quantity  복구할 수량
     */
    @PutMapping("/api/products/{productId}/stock/increase")
    void increaseStock(@PathVariable("productId") Long productId,
            @RequestParam("quantity") Integer quantity);
}
