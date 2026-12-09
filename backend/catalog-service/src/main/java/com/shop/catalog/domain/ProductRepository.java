package com.shop.catalog.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByDeletedFalseAndStatus(String status, Pageable pageable);
    Page<Product> findByDeletedFalseAndStatusAndCategoryId(String status, Long categoryId, Pageable pageable);
    Optional<Product> findBySlugAndDeletedFalse(String slug);
}
