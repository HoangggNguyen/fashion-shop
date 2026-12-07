package com.shop.catalog.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="product_images") @Getter @Setter
public class ProductImage extends BaseEntity {
    @Column(name="product_id", nullable=false) private Long productId;
    private String color;
    @Column(nullable=false, length=2048) private String url;
    @Column(name="sort_order", nullable=false) private Integer sortOrder = 0;
    @Column(name="is_primary", nullable=false) private boolean primary = false;
}
