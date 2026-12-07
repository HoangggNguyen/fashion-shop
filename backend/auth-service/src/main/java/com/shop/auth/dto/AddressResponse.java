package com.shop.auth.dto;

public record AddressResponse(Long id, String receiverName, String phone, String province,
                              String district, String ward, String street, boolean defaultAddress) { }
