package com.shop.promotion.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CouponResponse(Long id, String code, String description, String status, String discountType,
                             BigDecimal discountValue, BigDecimal minOrderValue, Instant startsAt,
                             Instant endsAt, Integer usageLimit, int usedCount) { }
