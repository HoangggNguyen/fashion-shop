package com.shop.catalog.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "reviews") @Getter @Setter @NoArgsConstructor
public class Review extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "order_id", nullable = false) private Long orderId;
    @Column(nullable = false) private int rating;
    @Column(length = 2000) private String comment;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private ReviewStatus status;
}
