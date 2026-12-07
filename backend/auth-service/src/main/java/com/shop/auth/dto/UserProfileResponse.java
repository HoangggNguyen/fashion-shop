package com.shop.auth.dto;

import java.time.LocalDate;

public record UserProfileResponse(Long id, String email, String fullName, String phone,
                                  String gender, LocalDate birthDate, String avatarUrl, String role) { }
