package com.example.hotelmanagement.dto;

import com.example.hotelmanagement.enums.Role;

public record UserOutputDto(
        String tenantDomain,
        String firstName,
        String middleName,
        String lastName,
        Role role,
        String email
) {
}
