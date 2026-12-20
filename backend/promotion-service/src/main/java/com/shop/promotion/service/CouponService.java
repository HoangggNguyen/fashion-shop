package com.shop.promotion.service;

import com.shop.common.api.PageResponse;
import com.shop.promotion.dto.CouponResponse;
import com.shop.promotion.dto.CouponValidationRequest;
import com.shop.promotion.dto.CouponValidationResponse;
import com.shop.promotion.dto.CouponWriteRequest;

public interface CouponService {
    PageResponse<CouponResponse> list(String query, int page, int size);
    CouponResponse create(CouponWriteRequest request);
    CouponResponse update(Long id, CouponWriteRequest request);
    CouponValidationResponse validate(CouponValidationRequest request);
}
