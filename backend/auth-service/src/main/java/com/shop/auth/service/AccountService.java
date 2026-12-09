package com.shop.auth.service;

import com.shop.auth.dto.AddressRequest;
import com.shop.auth.dto.AddressResponse;
import com.shop.auth.dto.UpdateProfileRequest;
import com.shop.auth.dto.UserProfileResponse;
import java.util.List;

public interface AccountService {
    UserProfileResponse profile(Long userId);
    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);
    void changePassword(Long userId, String currentPassword, String newPassword);
    List<AddressResponse> addresses(Long userId);
    AddressResponse createAddress(Long userId, AddressRequest request);
    AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request);
    void deleteAddress(Long userId, Long addressId);
    AddressResponse setDefaultAddress(Long userId, Long addressId);
}
