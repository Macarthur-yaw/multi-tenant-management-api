package com.example.hotelmanagement.dto;

public record TenantInputDto(

        String domain,
        String email,
        String password

) {
}
