package com.example.hotelmanagement.exceptions;

import com.example.hotelmanagement.ApiResponse;
import jakarta.servlet.http.HttpServlet;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameNotFoundException.class)
    public ApiResponse handleUserNotFound(
            UsernameNotFoundException ex,
            HttpServlet request
    ){
        return new ApiResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), ex.getMessage(), request.getServletName() );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ApiResponse handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServlet request
    ){
        return new ApiResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), ex.getMessage(), request.getServletName() );
    }

    @ExceptionHandler(DuplicateException.class)
    public ApiResponse handleDuplicateException(      DuplicateException ex,
                                                      HttpServlet request
    ){
        return new ApiResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), ex.getMessage(), request.getServletName() );
    }


}
