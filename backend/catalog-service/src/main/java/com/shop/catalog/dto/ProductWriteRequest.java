package com.shop.catalog.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductWriteRequest(@NotBlank @Size(max=255) String name,
        @NotBlank @Size(max=255) String slug, String description,
        @NotNull Long categoryId, Long brandId, @NotBlank String gender,
        @NotNull @DecimalMin("0") BigDecimal basePrice, @DecimalMin("0") BigDecimal salePrice,
        @NotBlank String status, String material) { }
