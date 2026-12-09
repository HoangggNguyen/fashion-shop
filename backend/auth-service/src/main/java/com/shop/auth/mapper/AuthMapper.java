package com.shop.auth.mapper;

import com.shop.auth.domain.entity.Address;
import com.shop.auth.domain.entity.User;
import com.shop.auth.dto.AddressResponse;
import com.shop.auth.dto.UserProfileResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    UserProfileResponse toProfile(User user);
    AddressResponse toAddress(Address address);
}
