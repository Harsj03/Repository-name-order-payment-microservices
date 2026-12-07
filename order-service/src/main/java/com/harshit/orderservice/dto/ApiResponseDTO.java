package com.harshit.orderservice.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ApiResponseDTO<T> {

    // Indicates whether the API operation was successful.
    private boolean success;

    // Provides a readable response message.
    private String message;

    // Holds the actual response data.
    // Generic type T allows different response DTOs.
    private T data;

    // Records when the API response was generated.
    private LocalDateTime timestamp;
}