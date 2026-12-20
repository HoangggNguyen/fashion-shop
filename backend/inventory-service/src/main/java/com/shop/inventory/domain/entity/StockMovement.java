package com.shop.inventory.domain.entity;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "stock_movements")
@Getter
@Setter
@NoArgsConstructor
public class StockMovement extends BaseEntity {
    @Column(name = "variant_id", nullable = false)
    private Long variantId;
    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 16)
    private MovementType type;
    @Column(nullable = false)
    private int quantity;
    @Column(length = 120)
    private String reference;
    @Column(length = 500)
    private String note;
}
