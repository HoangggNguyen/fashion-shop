package com.shop.auth.controller;

import com.shop.auth.dto.AddressRequest;
import com.shop.auth.dto.AddressResponse;
import com.shop.auth.dto.ChangePasswordRequest;
import com.shop.auth.dto.UpdateProfileRequest;
import com.shop.auth.dto.UserProfileResponse;
import com.shop.auth.service.AccountService;
import com.shop.common.api.ApiResponse;
import com.shop.common.security.RequireRole;
import com.shop.common.security.UserContext;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@RequireRole("CUSTOMER")
@Tag(name = "Customer account", description = "Hồ sơ cá nhân và địa chỉ giao hàng")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {
    private final AccountService accounts;

    @GetMapping("/users/me")
    public ApiResponse<UserProfileResponse> profile() { return ApiResponse.ok(accounts.profile(UserContext.requireUserId())); }

    @PutMapping("/users/me")
    public ApiResponse<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(accounts.updateProfile(UserContext.requireUserId(), request));
    }

    @PutMapping("/users/me/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        accounts.changePassword(UserContext.requireUserId(), request.currentPassword(), request.newPassword());
        return ApiResponse.ok();
    }

    @GetMapping("/addresses")
    public ApiResponse<List<AddressResponse>> addresses() { return ApiResponse.ok(accounts.addresses(UserContext.requireUserId())); }

    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(accounts.createAddress(UserContext.requireUserId(), request)));
    }

    @PutMapping("/addresses/{id}")
    public ApiResponse<AddressResponse> updateAddress(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok(accounts.updateAddress(UserContext.requireUserId(), id, request));
    }

    @DeleteMapping("/addresses/{id}")
    public ApiResponse<Void> deleteAddress(@PathVariable Long id) {
        accounts.deleteAddress(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }

    @PutMapping("/addresses/{id}/default")
    public ApiResponse<AddressResponse> setDefaultAddress(@PathVariable Long id) {
        return ApiResponse.ok(accounts.setDefaultAddress(UserContext.requireUserId(), id));
    }
}
