package com.example.orders.exception;

public class RestaurantUnavailableException extends RuntimeException {
    public RestaurantUnavailableException() {
        super("Restaurant Service is unavailable");
    }
}
