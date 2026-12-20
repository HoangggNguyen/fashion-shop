package com.shop.catalog.service.impl;

import com.shop.catalog.domain.ReviewRepository;
import com.shop.catalog.domain.ReviewStatus;
import com.shop.catalog.dto.AdminReviewResponse;
import com.shop.catalog.service.AdminReviewService;
import com.shop.common.api.PageResponse;
import com.shop.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AdminReviewServiceImpl implements AdminReviewService {
    private final ReviewRepository reviews;

    @Override @Transactional(readOnly = true)
    public PageResponse<AdminReviewResponse> list(int page, int size) {
        var result = reviews.findAll(PageRequest.of(Math.max(0, page), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(review -> new AdminReviewResponse(review.getId(), review.getProduct().getName(), review.getRating(), review.getStatus().name(), review.getComment(), review.getCreatedAt())));
    }

    @Override @Transactional
    public AdminReviewResponse changeStatus(Long id, ReviewStatus status) {
        var review = reviews.findById(id).orElseThrow(() -> new NotFoundException("Review not found"));
        review.setStatus(status);
        reviews.save(review);
        return new AdminReviewResponse(review.getId(), review.getProduct().getName(), review.getRating(), review.getStatus().name(), review.getComment(), review.getCreatedAt());
    }
}
