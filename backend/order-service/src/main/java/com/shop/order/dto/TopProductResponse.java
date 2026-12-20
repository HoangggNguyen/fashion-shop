package com.shop.order.dto;

import java.math.BigDecimal;

public record TopProductResponse(String name, String sku, long quantity, BigDecimal revenue) { }
