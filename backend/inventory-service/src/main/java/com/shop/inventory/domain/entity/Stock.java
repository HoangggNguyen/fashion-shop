package com.shop.inventory.domain.entity;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "stocks")
@Getter
@Setter
@NoArgsConstructor
public class Stock extends BaseEntity {
    @Column(name = "variant_id", nullable = false, unique = true)
    private Long variantId;
    @Column(nullable = false, unique = true, length = 100)
    private String sku;
    @Column(name = "product_name", nullable = false)
    private String productName;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false)
    private int reserved;
    @Version
    @Column(nullable = false)
    private long version;
}
