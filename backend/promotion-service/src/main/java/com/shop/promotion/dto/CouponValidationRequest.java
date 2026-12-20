package com.shop.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public record CouponValidationRequest(@NotBlank String code, @NotNull @DecimalMin("0") BigDecimal subtotal,
                                     @NotNull @DecimalMin("0") BigDecimal shippingFee) { }
