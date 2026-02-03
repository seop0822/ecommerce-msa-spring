package com.ecommerce.product.repository;

import com.ecommerce.product.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 카테고리 Repository
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 최상위 카테고리 목록 (parent가 null인 것)
     */
    List<Category> findByParentIsNullOrderByDisplayOrderAsc();

    /**
     * 특정 부모의 하위 카테고리
     */
    List<Category> findByParentIdOrderByDisplayOrderAsc(Long parentId);

    /**
     * 이름으로 검색
     */
    List<Category> findByNameContaining(String name);
}
