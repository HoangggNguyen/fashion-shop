package com.shop.order.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderListItemResponse(Long id, String orderNo, String name, BigDecimal total,
                                    String status, Instant createdAt) { }
