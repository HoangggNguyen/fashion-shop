package com.shop.order.domain.entity;

import java.util.Set;

public enum OrderStatus {
    PENDING(Set.of("CONFIRMED", "CANCELLED")),
    PENDING_PAYMENT(Set.of("CONFIRMED", "CANCELLED")),
    CONFIRMED(Set.of("PROCESSING", "CANCELLED")),
    PROCESSING(Set.of("SHIPPING")),
    SHIPPING(Set.of("DELIVERED")),
    DELIVERED(Set.of("COMPLETED", "RETURN_REQUESTED")),
    RETURN_REQUESTED(Set.of("RETURNED", "DELIVERED")),
    CANCELLED(Set.of()), COMPLETED(Set.of()), RETURNED(Set.of());

    private final Set<String> nextStatuses;

    OrderStatus(Set<String> nextStatuses) { this.nextStatuses = nextStatuses; }

    public boolean canTransitionTo(OrderStatus next) { return nextStatuses.contains(next.name()); }
}
