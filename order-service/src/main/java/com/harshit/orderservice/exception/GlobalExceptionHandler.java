package com.harshit.orderservice.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.harshit.orderservice.dto.ApiResponseDTO;

/**
 * Centralized exception handler for all REST controllers.
 * Handles validation and resource-not-found exceptions.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles request validation failures triggered by @Valid.
     *
     * @param exception contains details of validation errors
     * @return standardized API response with HTTP 400 Bad Request status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        ApiResponseDTO<Map<String, String>> response = new ApiResponseDTO<>();

        response.setSuccess(false);
        response.setMessage("Request validation failed");
        response.setData(errors);
        response.setTimestamp(LocalDateTime.now());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles requests for orders that do not exist.
     *
     * @param exception contains the order-not-found message
     * @return standardized API response with HTTP 404 Not Found status
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<String>> handleOrderNotFoundException(
            OrderNotFoundException exception) {

        ApiResponseDTO<String> response = new ApiResponseDTO<>();

        response.setSuccess(false);
        response.setMessage(exception.getMessage());
        response.setData(null);
        response.setTimestamp(LocalDateTime.now());

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
}