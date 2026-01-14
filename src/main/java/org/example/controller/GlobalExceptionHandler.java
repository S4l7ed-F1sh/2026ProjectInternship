package org.example.controller;

import org.example.dto.common.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ApiResponse<Void> handleUserNotFound(UserNotFoundException e) {
        return ApiResponse.error("USER_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(MessageDeliveryException.class)
    public ApiResponse<Void> handleMessageDelivery(MessageDeliveryException e) {
        return ApiResponse.error("MESSAGE_DELIVERY_FAILED", e.getMessage());
    }
}
