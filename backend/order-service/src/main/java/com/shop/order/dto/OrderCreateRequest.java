package com.shop.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OrderCreateRequest(@NotNull @Valid CheckoutAddressRequest address,
        @NotEmpty List<@Valid CheckoutItemRequest> items, @NotNull PaymentMethod paymentMethod,
        @Size(max = 60) String couponCode) {
    public enum PaymentMethod { COD, VNPAY }
}
