package com.shop.catalog.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="products") @Getter @Setter
public class Product extends BaseEntity {
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String slug;
    @Lob private String description;
    @Column(name="category_id", nullable=false) private Long categoryId;
    @Column(name="brand_id") private Long brandId;
    @Column(nullable=false) private String gender;
    @Column(name="base_price", nullable=false, precision=15, scale=0) private BigDecimal basePrice;
    @Column(name="sale_price", precision=15, scale=0) private BigDecimal salePrice;
    @Column(nullable=false) private String status = "ACTIVE";
    private String material;
    @Column(name="avg_rating", nullable=false) private BigDecimal avgRating = BigDecimal.ZERO;
    @Column(name="review_count", nullable=false) private Integer reviewCount = 0;
    @Column(name="sold_count", nullable=false) private Integer soldCount = 0;
    @Column(nullable=false) private boolean deleted = false;
}
