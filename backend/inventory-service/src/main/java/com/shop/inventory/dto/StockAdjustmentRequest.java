package com.shop.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StockAdjustmentRequest(@Min(0) int quantity, @NotBlank @Size(max = 500) String note) { }
