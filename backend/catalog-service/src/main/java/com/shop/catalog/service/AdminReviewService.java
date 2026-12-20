package com.shop.catalog.service;

import com.shop.catalog.domain.ReviewStatus;
import com.shop.catalog.dto.AdminReviewResponse;
import com.shop.common.api.PageResponse;

public interface AdminReviewService {
    PageResponse<AdminReviewResponse> list(int page, int size);
    AdminReviewResponse changeStatus(Long id, ReviewStatus status);
}
