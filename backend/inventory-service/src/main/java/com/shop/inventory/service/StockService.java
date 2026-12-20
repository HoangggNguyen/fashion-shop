package com.shop.inventory.service;

import com.shop.common.api.PageResponse;
import com.shop.inventory.dto.CreateStockRequest;
import com.shop.inventory.dto.StockAdjustmentRequest;
import com.shop.inventory.dto.StockMovementResponse;
import com.shop.inventory.dto.StockResponse;
import java.util.List;

public interface StockService {
    PageResponse<StockResponse> list(String sku, boolean lowStock, int page, int size);
    StockResponse adjust(Long variantId, StockAdjustmentRequest request);
    List<StockMovementResponse> movements(Long variantId);
    StockResponse create(CreateStockRequest request);
}
