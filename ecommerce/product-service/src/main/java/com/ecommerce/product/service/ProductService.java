package com.ecommerce.product.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.product.domain.Category;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 상품 서비스
 * 
 * @Transactional(readOnly = true) - 클래스 기본: 읽기 전용
 * @Transactional - 쓰기 메서드에 개별 적용
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    /**
     * 상품 등록
     */
    @Transactional
    public ProductResponse create(ProductRequest request, Long sellerId) {

        // 카테고리 조회 (선택적)
        Category category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
        }

        // Builder 패턴으로 엔티티 생성
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .category(category)
                .imageUrl(request.imageUrl())
                .sellerId(sellerId)
                .build();

        Product saved = productRepository.save(product);
        log.info("상품 등록: id={}, name={}", saved.getId(), saved.getName());

        return ProductResponse.from(saved);
    }

    /**
     * 상품 단건 조회
     */
    public ProductResponse findById(Long id) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        return ProductResponse.from(product);
    }

    /**
     * 상품 목록 (페이징)
     */
    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepository.findByDeletedAtIsNull(pageable)
                .map(ProductResponse::from);
    }

    /**
     * 상품 검색
     */
    public Page<ProductResponse> search(String keyword, Pageable pageable) {
        return productRepository.searchByName(keyword, pageable)
                .map(ProductResponse::from);
    }

    /**
     * 상품 수정
     */
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        product.update(
                request.name(),
                request.description(),
                request.price(),
                request.imageUrl());

        log.info("상품 수정: id={}", id);
        return ProductResponse.from(product);
    }

    /**
     * 상품 삭제 (소프트 삭제)
     */
    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        product.delete();
        log.info("상품 삭제: id={}", id);
    }

    /**
     * 재고 차감 (주문 시)
     * 
     * 주의: 현재 이 메서드는 동시성 제어가 적용되어 있지 않습니다.
     * 외부에서 Facade(예: RedissonLockStockFacade)를 통해 분산 락을 획득한 후 이 메서드를 호출해야만
     * 동시성 문제가 발생하지 않습니다.
     */
    @Transactional
    public void decreaseStock(Long id, Integer quantity) {
        // 분산 락 기반 조회 (비관적 락 제거됨)
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        if (product.getStock() < quantity) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
        }

        product.reduceStock(quantity);
        log.info("재고 차감: productId={}, quantity={}, 남은재고={}", id, quantity, product.getStock());
    }

    /**
     * 재고 복구 (취소/환불 시)
     */
    @Transactional
    public void increaseStock(Long id, Integer quantity) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        product.addStock(quantity);
        log.info("재고 복구: productId={}, quantity={}, 현재재고={}", id, quantity, product.getStock());
    }
}
