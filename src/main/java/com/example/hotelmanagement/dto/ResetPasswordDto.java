package com.example.hotelmanagement.dto;

public record ResetPasswordDto(
        String newPassword,
        String emailAddress
) {
}
