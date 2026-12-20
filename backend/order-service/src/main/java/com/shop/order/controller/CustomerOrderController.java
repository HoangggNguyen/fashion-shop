package com.shop.order.controller;

import com.shop.common.api.ApiResponse;
import com.shop.common.api.PageResponse;
import com.shop.common.security.RequireRole;
import com.shop.common.security.UserContext;
import com.shop.order.dto.OrderListItemResponse;
import com.shop.order.dto.OrderCreateRequest;
import com.shop.order.service.AdminOrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequireRole("CUSTOMER")
@RequiredArgsConstructor
@Tag(name = "Customer — Orders", description = "Tạo đơn hàng và xem lịch sử mua hàng")
@SecurityRequirement(name = "bearerAuth")
public class CustomerOrderController {
    private final AdminOrderService orders;

    @GetMapping("/my")
    public ApiResponse<PageResponse<OrderListItemResponse>> myOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(orders.customerOrders(UserContext.requireUserId(), page, size));
    }

    @PostMapping
    public ApiResponse<OrderListItemResponse> create(@Valid @RequestBody OrderCreateRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        return ApiResponse.ok(orders.createOrder(UserContext.requireUserId(), idempotencyKey, request));
    }
}
