package com.shop.inventory.controller;

import com.shop.common.api.ApiResponse;
import com.shop.common.api.PageResponse;
import com.shop.common.security.RequireRole;
import com.shop.inventory.dto.StockAdjustmentRequest;
import com.shop.inventory.dto.CreateStockRequest;
import com.shop.inventory.dto.StockMovementResponse;
import com.shop.inventory.dto.StockResponse;
import com.shop.inventory.service.StockService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
@RequireRole("ADMIN")
@RequiredArgsConstructor
@Tag(name = "Admin — Inventory", description = "Tra cứu và điều chỉnh tồn kho")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {
    private final StockService stocks;

    @GetMapping
    public ApiResponse<PageResponse<StockResponse>> list(
            @RequestParam(required = false) String sku,
            @RequestParam(defaultValue = "false") boolean lowStock,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(stocks.list(sku, lowStock, page, size));
    }

    @PostMapping
    public ApiResponse<StockResponse> create(@Valid @RequestBody CreateStockRequest request) {
        return ApiResponse.ok(stocks.create(request));
    }

    @PutMapping("/{variantId}")
    public ApiResponse<StockResponse> adjust(@PathVariable Long variantId,
            @Valid @RequestBody StockAdjustmentRequest request) {
        return ApiResponse.ok(stocks.adjust(variantId, request));
    }

    @GetMapping("/{variantId}/movements")
    public ApiResponse<List<StockMovementResponse>> movements(@PathVariable Long variantId) {
        return ApiResponse.ok(stocks.movements(variantId));
    }
}
