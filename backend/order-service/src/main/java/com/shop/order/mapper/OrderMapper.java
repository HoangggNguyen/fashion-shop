package com.shop.order.mapper;

import com.shop.order.domain.entity.OrderEntity;
import com.shop.order.dto.OrderListItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "name", source = "customerName")
    OrderListItemResponse toListItem(OrderEntity order);
}
