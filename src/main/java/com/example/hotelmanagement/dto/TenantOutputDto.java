package com.example.hotelmanagement.dto;

import java.util.List;
import java.util.UUID;

public record TenantOutputDto(
        UUID tenantId,
        String name,
        String email,
        List<UserOutputDto> users
) {
}
