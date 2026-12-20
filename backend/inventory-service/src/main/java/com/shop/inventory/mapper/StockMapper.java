package com.shop.inventory.mapper;

import com.shop.inventory.domain.entity.Stock;
import com.shop.inventory.domain.entity.StockMovement;
import com.shop.inventory.dto.StockMovementResponse;
import com.shop.inventory.dto.StockResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMapper {
    @Mapping(target = "name", source = "productName")
    @Mapping(target = "available", expression = "java(stock.getQuantity() - stock.getReserved())")
    @Mapping(target = "status", expression = "java(stock.getQuantity() - stock.getReserved() <= 5 ? \"LOW_STOCK\" : \"IN_STOCK\")")
    StockResponse toResponse(Stock stock);

    StockMovementResponse toMovementResponse(StockMovement movement);
}
