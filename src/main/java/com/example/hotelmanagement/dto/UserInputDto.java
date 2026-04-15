package com.example.hotelmanagement.dto;

import com.example.hotelmanagement.enums.Role;

public record UserInputDto(
        String email,
        Role role

) {
}
