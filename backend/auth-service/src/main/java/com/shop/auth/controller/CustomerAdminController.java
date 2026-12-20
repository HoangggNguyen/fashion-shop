package com.shop.auth.controller;

import com.shop.auth.dto.CustomerSummaryResponse;
import com.shop.auth.domain.enums.UserStatus;
import com.shop.auth.dto.UpdateUserStatusRequest;
import com.shop.auth.dto.UserProfileResponse;
import com.shop.auth.service.CustomerAdminService;
import com.shop.common.api.ApiResponse;
import com.shop.common.api.PageResponse;
import com.shop.common.security.RequireRole;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequireRole("ADMIN")
@RequiredArgsConstructor
@Tag(name = "Admin — Customers", description = "Tra cứu khách hàng và cập nhật trạng thái tài khoản")
@SecurityRequirement(name = "bearerAuth")
public class CustomerAdminController {
    private final CustomerAdminService customers;

    @GetMapping
    public ApiResponse<PageResponse<CustomerSummaryResponse>> listCustomers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.ok(customers.listCustomers(email, status, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserProfileResponse> customer(@PathVariable Long id) {
        return ApiResponse.ok(customers.getCustomer(id));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<UserProfileResponse> changeStatus(@PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        return ApiResponse.ok(customers.changeStatus(id, request));
    }
}
