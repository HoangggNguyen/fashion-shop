package com.shop.promotion.controller;

import com.shop.common.api.ApiResponse;
import com.shop.common.api.PageResponse;
import com.shop.common.security.RequireRole;
import com.shop.promotion.dto.CouponResponse;
import com.shop.promotion.dto.CouponValidationRequest;
import com.shop.promotion.dto.CouponValidationResponse;
import com.shop.promotion.dto.CouponWriteRequest;
import com.shop.promotion.service.CouponService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/v1/coupons") @RequiredArgsConstructor
@Tag(name = "Promotions", description = "Tạo và kiểm tra mã khuyến mãi")
public class CouponController {
    private final CouponService coupons;

    @GetMapping @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth")
    public ApiResponse<PageResponse<CouponResponse>> list(@RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.ok(coupons.list(q, page, size));
    }

    @PostMapping @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CouponResponse>> create(@Valid @RequestBody CouponWriteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(coupons.create(request)));
    }

    @PutMapping("/{id}") @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth")
    public ApiResponse<CouponResponse> update(@PathVariable Long id, @Valid @RequestBody CouponWriteRequest request) {
        return ApiResponse.ok(coupons.update(id, request));
    }

    @PostMapping("/validate") @SecurityRequirement(name = "bearerAuth")
    public ApiResponse<CouponValidationResponse> validate(@Valid @RequestBody CouponValidationRequest request) {
        return ApiResponse.ok(coupons.validate(request));
    }
}
