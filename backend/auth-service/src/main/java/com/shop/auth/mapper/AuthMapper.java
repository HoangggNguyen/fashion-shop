package com.shop.auth.mapper;

import com.shop.auth.domain.entity.Address;
import com.shop.auth.domain.entity.User;
import com.shop.auth.dto.AddressResponse;
import com.shop.auth.dto.CustomerSummaryResponse;
import com.shop.auth.dto.UserProfileResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    UserProfileResponse toProfile(User user);

    @Mapping(target = "name", source = "fullName")
    CustomerSummaryResponse toCustomerSummary(User user);

    AddressResponse toAddress(Address address);
}
