package com.shop.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminStatsResponse(BigDecimal revenue, long orderCount, long pendingOrders,
                                 long customerCount, List<TopProductResponse> topProducts) { }
