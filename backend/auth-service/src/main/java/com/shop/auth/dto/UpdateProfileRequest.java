package com.shop.auth.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateProfileRequest(@Size(max = 255) String fullName, @Size(max = 32) String phone,
                                   @Size(max = 32) String gender, LocalDate birthDate,
                                   @Size(max = 2048) String avatarUrl) { }
