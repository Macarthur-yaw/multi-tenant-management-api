package com.example.hotelmanagement.dto;

public record TenantLoginInputDto(
        String domain,
        String userEmail,
        String userPassword
) {
}
