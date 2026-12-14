package com.example.orders.exception;

public class DishNotFoundException extends RuntimeException {
    public DishNotFoundException(String item) {
        super("Dish is not on the menu: " + item);
    }
}
