package com.shop.promotion.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "coupons")
@Getter @Setter @NoArgsConstructor
public class Coupon extends BaseEntity {
    @Column(nullable = false, unique = true, length = 60) private String code;
    @Column(length = 500) private String description;
    @Column(name = "discount_type", nullable = false, length = 16) private String discountType;
    @Column(name = "discount_value", nullable = false, precision = 15, scale = 0) private BigDecimal discountValue;
    @Column(name = "min_order_value", nullable = false, precision = 15, scale = 0) private BigDecimal minOrderValue = BigDecimal.ZERO;
    @Column(name = "starts_at") private Instant startsAt;
    @Column(name = "ends_at") private Instant endsAt;
    @Column(name = "usage_limit") private Integer usageLimit;
    @Column(name = "used_count", nullable = false) private int usedCount;
    @Column(nullable = false) private boolean active = true;
}
