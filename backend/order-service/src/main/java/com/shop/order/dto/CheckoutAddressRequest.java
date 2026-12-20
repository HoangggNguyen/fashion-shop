package com.shop.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckoutAddressRequest(@NotBlank @Size(max = 255) String receiverName,
        @NotBlank @Size(max = 32) String phone, @NotBlank @Size(max = 255) String province,
        @NotBlank @Size(max = 255) String district, @NotBlank @Size(max = 255) String ward,
        @NotBlank @Size(max = 255) String street) { }
