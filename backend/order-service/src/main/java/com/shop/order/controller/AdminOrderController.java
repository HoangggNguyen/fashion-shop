package com.shop.order.controller;

import com.shop.common.api.ApiResponse;
import com.shop.common.api.PageResponse;
import com.shop.common.security.RequireRole;
import com.shop.order.domain.entity.OrderStatus;
import com.shop.order.dto.AdminStatsResponse;
import com.shop.order.dto.OrderListItemResponse;
import com.shop.order.dto.OrderStatusChangeRequest;
import com.shop.order.service.AdminOrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequireRole("ADMIN")
@RequiredArgsConstructor
@Tag(name = "Admin — Orders", description = "Quản lý đơn hàng và thống kê doanh thu")
@SecurityRequirement(name = "bearerAuth")
public class AdminOrderController {
    private final AdminOrderService orders;


    @GetMapping("/orders")
    public ApiResponse<PageResponse<OrderListItemResponse>> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(orders.list(status, from, to, q, page, size));
    }

    @PutMapping("/orders/{orderNo}/status")
    public ApiResponse<OrderListItemResponse> changeStatus(@PathVariable String orderNo,
            @Valid @RequestBody OrderStatusChangeRequest request) {
        return ApiResponse.ok(orders.changeStatus(orderNo, request));
    }

    @GetMapping("/stats/summary")
    public ApiResponse<AdminStatsResponse> stats() {
        return ApiResponse.ok(orders.stats());
    }
}
