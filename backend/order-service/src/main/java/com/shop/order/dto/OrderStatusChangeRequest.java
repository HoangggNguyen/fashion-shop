package com.shop.order.dto;

import com.shop.order.domain.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusChangeRequest(@NotNull OrderStatus status, @Size(max = 500) String note) { }
