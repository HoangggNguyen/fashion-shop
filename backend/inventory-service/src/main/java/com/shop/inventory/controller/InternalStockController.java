package com.shop.inventory.controller;

import com.shop.common.api.ApiResponse;
import com.shop.inventory.dto.CreateStockRequest;
import com.shop.inventory.dto.StockResponse;
import com.shop.inventory.service.StockService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/stocks")
@RequiredArgsConstructor
@Hidden
public class InternalStockController {
    private final StockService stocks;

    @PostMapping
    public ResponseEntity<ApiResponse<StockResponse>> create(@Valid @RequestBody CreateStockRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(stocks.create(request)));
    }
}
