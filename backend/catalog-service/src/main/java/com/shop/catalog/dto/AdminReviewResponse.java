package com.shop.catalog.dto;

import java.time.Instant;

public record AdminReviewResponse(Long id, String name, int rating, String status, String comment, Instant createdAt) { }
