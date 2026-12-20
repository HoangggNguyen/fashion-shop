package com.shop.promotion.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record CouponWriteRequest(@NotBlank @Size(max = 60) String code, @Size(max = 500) String description,
        @NotBlank String discountType, @NotNull @DecimalMin("0.01") BigDecimal discountValue,
        @NotNull @DecimalMin("0") BigDecimal minOrderValue, Instant startsAt, Instant endsAt,
        Integer usageLimit, boolean active) { }
