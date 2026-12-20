package com.shop.promotion.service.impl;

import com.shop.common.api.PageResponse;
import com.shop.common.exception.BusinessException;
import com.shop.common.exception.ErrorCode;
import com.shop.common.exception.NotFoundException;
import com.shop.promotion.domain.Coupon;
import com.shop.promotion.domain.CouponRepository;
import com.shop.promotion.dto.CouponResponse;
import com.shop.promotion.dto.CouponValidationRequest;
import com.shop.promotion.dto.CouponValidationResponse;
import com.shop.promotion.dto.CouponWriteRequest;
import com.shop.promotion.service.CouponService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {
    private final CouponRepository coupons;

    @Override @Transactional(readOnly = true)
    public PageResponse<CouponResponse> list(String query, int page, int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        var results = query == null || query.isBlank() ? coupons.findAll(pageable) : coupons.findByCodeContainingIgnoreCase(query.trim(), pageable);
        return PageResponse.from(results.map(this::response));
    }

    @Override @Transactional
    public CouponResponse create(CouponWriteRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (coupons.findByCodeIgnoreCase(code).isPresent()) throw new BusinessException(ErrorCode.CONFLICT, "Coupon code already exists");
        Coupon coupon = new Coupon(); apply(coupon, request, code); return response(coupons.save(coupon));
    }

    @Override @Transactional
    public CouponResponse update(Long id, CouponWriteRequest request) {
        Coupon coupon = coupons.findById(id).orElseThrow(() -> new NotFoundException("Coupon not found"));
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        coupons.findByCodeIgnoreCase(code).filter(existing -> !existing.getId().equals(id))
            .ifPresent(existing -> { throw new BusinessException(ErrorCode.CONFLICT, "Coupon code already exists"); });
        apply(coupon, request, code); return response(coupons.save(coupon));
    }

    @Override @Transactional(readOnly = true)
    public CouponValidationResponse validate(CouponValidationRequest request) {
        Coupon coupon = coupons.findByCodeIgnoreCase(request.code().trim()).orElse(null);
        if (coupon == null) return invalid(request.code(), "Mã ưu đãi không tồn tại.");
        Instant now = Instant.now();
        if (!coupon.isActive() || (coupon.getStartsAt() != null && now.isBefore(coupon.getStartsAt()))
                || (coupon.getEndsAt() != null && now.isAfter(coupon.getEndsAt()))
                || (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit())) return invalid(coupon.getCode(), "Mã ưu đãi đã hết hạn hoặc không còn hiệu lực.");
        if (request.subtotal().compareTo(coupon.getMinOrderValue()) < 0) return invalid(coupon.getCode(), "Đơn hàng chưa đạt giá trị tối thiểu.");
        BigDecimal discount = "PERCENT".equals(coupon.getDiscountType())
            ? request.subtotal().multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
            : coupon.getDiscountValue();
        discount = discount.min(request.subtotal());
        return new CouponValidationResponse(true, coupon.getCode(), discount, "Mã ưu đãi hợp lệ.");
    }

    private void apply(Coupon coupon, CouponWriteRequest request, String code) {
        String type = request.discountType().trim().toUpperCase(Locale.ROOT);
        if (!type.equals("PERCENT") && !type.equals("FIXED")) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "discountType must be PERCENT or FIXED");
        if (type.equals("PERCENT") && request.discountValue().compareTo(BigDecimal.valueOf(100)) > 0) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Percent discount cannot exceed 100");
        if (request.startsAt() != null && request.endsAt() != null && request.startsAt().isAfter(request.endsAt())) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "startsAt must be before endsAt");
        coupon.setCode(code); coupon.setDescription(request.description()); coupon.setDiscountType(type); coupon.setDiscountValue(request.discountValue());
        coupon.setMinOrderValue(request.minOrderValue()); coupon.setStartsAt(request.startsAt()); coupon.setEndsAt(request.endsAt());
        coupon.setUsageLimit(request.usageLimit()); coupon.setActive(request.active());
    }

    private CouponResponse response(Coupon coupon) {
        String status = !coupon.isActive() ? "INACTIVE" : coupon.getEndsAt() != null && coupon.getEndsAt().isBefore(Instant.now()) ? "EXPIRED" : "ACTIVE";
        return new CouponResponse(coupon.getId(), coupon.getCode(), coupon.getDescription(), status, coupon.getDiscountType(), coupon.getDiscountValue(), coupon.getMinOrderValue(), coupon.getStartsAt(), coupon.getEndsAt(), coupon.getUsageLimit(), coupon.getUsedCount());
    }
    private CouponValidationResponse invalid(String code, String message) { return new CouponValidationResponse(false, code, BigDecimal.ZERO, message); }
}
