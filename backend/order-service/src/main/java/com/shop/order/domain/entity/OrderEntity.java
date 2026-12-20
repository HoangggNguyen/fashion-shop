package com.shop.order.domain.entity;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class OrderEntity extends BaseEntity {
    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "customer_name", nullable = false)
    private String customerName;
    @Column(name = "customer_phone", length = 32)
    private String customerPhone;
    @Column(name = "shipping_province", nullable = false, length = 255) private String shippingProvince;
    @Column(name = "shipping_district", nullable = false, length = 255) private String shippingDistrict;
    @Column(name = "shipping_ward", nullable = false, length = 255) private String shippingWard;
    @Column(name = "shipping_street", nullable = false, length = 255) private String shippingStreet;
    @Column(name = "idempotency_key", unique = true, length = 64) private String idempotencyKey;
    @Column(nullable = false, precision = 15, scale = 0) private BigDecimal subtotal = BigDecimal.ZERO;
    @Column(name = "shipping_fee", nullable = false, precision = 15, scale = 0) private BigDecimal shippingFee = BigDecimal.ZERO;
    @Column(name = "discount_amount", nullable = false, precision = 15, scale = 0) private BigDecimal discountAmount = BigDecimal.ZERO;
    @Column(name = "coupon_code", length = 60) private String couponCode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderStatus status;
    @Column(name = "payment_status", nullable = false, length = 16)
    private String paymentStatus;
    @Column(name = "payment_method", nullable = false, length = 16) private String paymentMethod;
    @Column(name = "paid_at") private java.time.Instant paidAt;
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal total;
}
