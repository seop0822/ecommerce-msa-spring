package com.ecommerce.product.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 상품 Entity
 * 
 * [설계 포인트]
 * - price: BigDecimal (금액은 항상 BigDecimal!)
 * - stock: 재고 수량 (동시성 처리 필요)
 * - deletedAt: 소프트 삭제
 */
@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ⭐ 낙관적 락 - 동시 수정 감지
     * JPA가 UPDATE 시 version 값을 자동으로 체크하고 증가시킴
     * 동시에 같은 데이터를 수정하면 OptimisticLockException 발생
     */
    @Version
    private Long version;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 가격 - BigDecimal 사용 (소수점 정확성)
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /**
     * 재고 수량
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer stock = 0;

    /**
     * 상품 상태
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;

    /**
     * 카테고리 (ManyToOne)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * 상품 이미지 URL
     */
    private String imageUrl;

    /**
     * 판매자 ID (User Service와 연동)
     */
    private Long sellerId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 소프트 삭제
     */
    private LocalDateTime deletedAt;

    // ============ Business Methods ============

    /**
     * 상품 정보 수정
     */
    public void update(String name, String description, BigDecimal price, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    /**
     * 재고 증가
     */
    public void addStock(int quantity) {
        this.stock += quantity;
        if (this.status == ProductStatus.OUT_OF_STOCK && this.stock > 0) {
            this.status = ProductStatus.ACTIVE;
        }
    }

    /**
     * 재고 감소 (주문 시 사용)
     * 
     * @throws IllegalStateException 재고 부족 시
     */
    public void reduceStock(int quantity) {
        if (this.stock < quantity) {
            throw new IllegalStateException("재고가 부족합니다. 현재 재고: " + this.stock);
        }
        this.stock -= quantity;
        if (this.stock == 0) {
            this.status = ProductStatus.OUT_OF_STOCK;
        }
    }

    /**
     * 상품 활성화
     */
    public void activate() {
        this.status = ProductStatus.ACTIVE;
    }

    /**
     * 상품 비활성화
     */
    public void deactivate() {
        this.status = ProductStatus.INACTIVE;
    }

    /**
     * 소프트 삭제
     */
    public void delete() {
        this.deletedAt = LocalDateTime.now();
        this.status = ProductStatus.INACTIVE;
    }

    /**
     * 카테고리 변경
     */
    public void changeCategory(Category category) {
        this.category = category;
    }

    // ============ JPA Callbacks ============

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
