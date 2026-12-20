package com.shop.auth.service;

import com.shop.auth.dto.CustomerSummaryResponse;
import com.shop.auth.domain.enums.UserStatus;
import com.shop.auth.dto.UserProfileResponse;
import com.shop.auth.dto.UpdateUserStatusRequest;
import com.shop.common.api.PageResponse;

public interface CustomerAdminService {
    PageResponse<CustomerSummaryResponse> listCustomers(String email, UserStatus status, int page, int size);
    UserProfileResponse getCustomer(Long id);
    UserProfileResponse changeStatus(Long id, UpdateUserStatusRequest request);
}
