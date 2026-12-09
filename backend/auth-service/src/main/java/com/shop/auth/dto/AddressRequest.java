package com.shop.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(@NotBlank @Size(max = 255) String receiverName,
                             @NotBlank @Size(max = 32) String phone,
                             @NotBlank @Size(max = 255) String province,
                             @NotBlank @Size(max = 255) String district,
                             @NotBlank @Size(max = 255) String ward,
                             @NotBlank @Size(max = 255) String street,
                             boolean defaultAddress) { }
