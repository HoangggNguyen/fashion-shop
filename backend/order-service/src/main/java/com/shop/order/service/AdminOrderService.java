package com.shop.order.service;

import com.shop.common.api.PageResponse;
import com.shop.order.domain.entity.OrderStatus;
import com.shop.order.dto.AdminStatsResponse;
import com.shop.order.dto.OrderListItemResponse;
import com.shop.order.dto.OrderCreateRequest;
import com.shop.order.dto.OrderStatusChangeRequest;
import java.time.LocalDate;

public interface AdminOrderService {
    PageResponse<OrderListItemResponse> customerOrders(Long userId, int page, int size);
    OrderListItemResponse createOrder(Long userId, String idempotencyKey, OrderCreateRequest request);
    PageResponse<OrderListItemResponse> list(OrderStatus status, LocalDate from, LocalDate to, String query, int page, int size);
    OrderListItemResponse changeStatus(String orderNo, OrderStatusChangeRequest request);
    AdminStatsResponse stats();
}
