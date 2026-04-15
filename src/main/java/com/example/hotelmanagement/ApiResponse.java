package com.example.hotelmanagement;

import java.time.LocalDateTime;

public record ApiResponse(
        LocalDateTime timestamp,
        int statusCode,
        String message,
        String path

) {
}
