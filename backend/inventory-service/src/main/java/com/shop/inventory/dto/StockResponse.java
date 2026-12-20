package com.shop.inventory.dto;

public record StockResponse(Long id, Long variantId, String sku, String name, int quantity,
                            int reserved, int available, String status) { }
