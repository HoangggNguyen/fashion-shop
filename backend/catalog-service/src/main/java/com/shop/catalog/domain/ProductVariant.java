package com.shop.catalog.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="product_variants") @Getter @Setter
public class ProductVariant extends BaseEntity {
    @Column(name="product_id", nullable=false) private Long productId;
    @Column(nullable=false, unique=true) private String sku;
    @Column(nullable=false) private String color;
    @Column(name="color_hex") private String colorHex;
    @Column(nullable=false) private String size;
    @Column(name="price_override", precision=15, scale=0) private BigDecimal priceOverride;
    @Column(nullable=false) private boolean active = true;
}
