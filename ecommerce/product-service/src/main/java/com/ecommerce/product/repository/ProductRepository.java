package com.ecommerce.product.repository;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 상품 Repository
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 삭제되지 않은 상품 조회
     */
    Optional<Product> findByIdAndDeletedAtIsNull(Long id);

    /**
     * 상태별 상품 목록 (페이징)
     */
    Page<Product> findByStatusAndDeletedAtIsNull(ProductStatus status, Pageable pageable);

    /**
     * 카테고리별 상품 목록
     */
    Page<Product> findByCategoryIdAndDeletedAtIsNull(Long categoryId, Pageable pageable);

    /**
     * 상품명 검색
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% AND p.deletedAt IS NULL")
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 판매자별 상품 목록
     */
    List<Product> findBySellerIdAndDeletedAtIsNull(Long sellerId);

    /**
     * 활성 상품 전체 (페이징)
     */
    Page<Product> findByDeletedAtIsNull(Pageable pageable);

    /**
     * 비관적 락을 분산 락으로 대체했으므로 제거됨
     * 일반 조회를 위해 findByIdAndDeletedAtIsNull() 사용 권장
     */
}
