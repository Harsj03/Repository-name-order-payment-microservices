package com.harshit.orderservice.exception;

/**
 * Custom exception thrown when the requested order does not exist.
 */
public class OrderNotFoundException extends RuntimeException {

    /**
     * Creates an exception with a descriptive error message.
     *
     * @param message describes why the requested order was not found
     */
    public OrderNotFoundException(String message) {
        super(message);
    }
}