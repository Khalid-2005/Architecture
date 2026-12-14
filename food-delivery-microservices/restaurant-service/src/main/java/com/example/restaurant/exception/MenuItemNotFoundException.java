package com.example.restaurant.exception;

public class MenuItemNotFoundException extends RuntimeException {

    public MenuItemNotFoundException(String item) {
        super("Menu item not found: " + item);
    }
}
