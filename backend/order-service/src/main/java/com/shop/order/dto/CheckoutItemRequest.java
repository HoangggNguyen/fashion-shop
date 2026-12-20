package com.shop.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckoutItemRequest(@NotBlank @Size(max = 255) String productSlug, @Min(1) @Max(10) int quantity) { }
