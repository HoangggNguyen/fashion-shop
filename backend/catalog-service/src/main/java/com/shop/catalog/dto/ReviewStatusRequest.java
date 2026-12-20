package com.shop.catalog.dto;

import com.shop.catalog.domain.ReviewStatus;
import jakarta.validation.constraints.NotNull;

public record ReviewStatusRequest(@NotNull ReviewStatus status) { }
