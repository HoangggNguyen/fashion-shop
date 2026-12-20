package com.shop.catalog.controller;

import com.shop.catalog.domain.*;
import com.shop.catalog.dto.ProductWriteRequest;
import com.shop.catalog.dto.AdminReviewResponse;
import com.shop.catalog.dto.ReviewStatusRequest;
import com.shop.catalog.service.CatalogService;
import com.shop.catalog.service.AdminReviewService;
import com.shop.common.api.ApiResponse;
import com.shop.common.api.PageResponse;
import com.shop.common.security.RequireRole;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
@Tag(name = "Catalog", description = "Sản phẩm, danh mục, thương hiệu và đánh giá")
public class CatalogController {
    private final CatalogService catalog;
    private final AdminReviewService reviews;
    @GetMapping("/reviews") @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth") public ApiResponse<PageResponse<AdminReviewResponse>> reviews(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return ApiResponse.ok(reviews.list(page,size)); }
    @PutMapping("/reviews/{id}/status") @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth") public ApiResponse<AdminReviewResponse> reviewStatus(@PathVariable Long id,@Valid @RequestBody ReviewStatusRequest request) { return ApiResponse.ok(reviews.changeStatus(id,request.status())); }
    @GetMapping("/products") public ApiResponse<PageResponse<Product>> products(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size, @RequestParam(required=false) Long categoryId) {
        return ApiResponse.ok(PageResponse.from(catalog.products(page,size,categoryId)));
    }
    @GetMapping("/products/{slug}") public ApiResponse<Product> product(@PathVariable String slug) { return ApiResponse.ok(catalog.bySlug(slug)); }
    @GetMapping("/categories") public ApiResponse<?> categories() { return ApiResponse.ok(catalog.categories()); }
    @GetMapping("/brands") public ApiResponse<?> brands() { return ApiResponse.ok(catalog.brands()); }
    @PostMapping("/products") @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth") public ResponseEntity<ApiResponse<Product>> create(@Valid @RequestBody ProductWriteRequest input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(catalog.create(input)));
    }
    @PutMapping("/products/{id}") @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth") public ApiResponse<Product> update(@PathVariable Long id,@Valid @RequestBody ProductWriteRequest input) { return ApiResponse.ok(catalog.update(id,input)); }
    @DeleteMapping("/products/{id}") @RequireRole("ADMIN") @SecurityRequirement(name = "bearerAuth") public ApiResponse<Void> delete(@PathVariable Long id) { catalog.delete(id); return ApiResponse.ok(); }
}
