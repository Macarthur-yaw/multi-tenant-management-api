package com.example.hotelmanagement.dto;

import com.example.hotelmanagement.enums.TenantRole;
import com.example.hotelmanagement.enums.TenantStatus;

import java.util.UUID;

public record NewTenantOutputDto(
        UUID tenantId,
        String name,
        String email,
        TenantStatus status,
        TenantRole tenantRole,
        String accessToken,
        String refreshToken
) {
}
