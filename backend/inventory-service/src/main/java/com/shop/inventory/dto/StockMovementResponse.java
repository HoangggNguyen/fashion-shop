package com.shop.inventory.dto;

import java.time.Instant;

public record StockMovementResponse(Long id, Long variantId, String type, int quantity,
                                    String reference, String note, Instant createdAt) { }
