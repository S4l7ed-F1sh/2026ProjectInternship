package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dto.common.ErrorResponse;
import org.example.exception.BaseException;
import org.example.exception.SystemException;
import org.example.exception.ValidationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBaseException(BaseException ex, HttpServletRequest request) {
        ErrorResponse response = buildErrorResponse(ex, request);
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ValidationException validationEx = ValidationException.fromBindingResult(ex.getBindingResult());
        ErrorResponse response = buildErrorResponse(validationEx, request);
        return ResponseEntity.status(400).body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        ValidationException validationEx = new ValidationException("VALIDATION_FAILED", "Validation Failed");
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String field = violation.getPropertyPath().toString();
            validationEx.addFieldError(field, violation.getMessage());
        }
        ErrorResponse response = buildErrorResponse(validationEx, request);
        return ResponseEntity.status(400).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception", ex);

        SystemException systemEx = SystemException.internalError("Unknown Error");
        ErrorResponse response = buildErrorResponse(systemEx, request);
        return ResponseEntity.status(500).body(response);
    }

    private ErrorResponse buildErrorResponse(BaseException ex, HttpServletRequest request) {
        ErrorResponse response = new ErrorResponse();
        response.setRequestId((String) request.getAttribute("requestId"));
        response.setPath(request.getRequestURI());
        response.setMethod(request.getMethod());
        response.setTimestamp(LocalDateTime.now());
        response.setError(ex.getCode());
        response.setMessage(ex.getMessage());
        response.setDetails(ex.getDetails());
        return response;
    }
}
