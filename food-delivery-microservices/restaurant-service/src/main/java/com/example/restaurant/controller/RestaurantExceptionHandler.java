package com.example.restaurant.controller;

import com.example.restaurant.exception.MenuItemNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestaurantExceptionHandler {

    @ExceptionHandler(MenuItemNotFoundException.class)
    public ResponseEntity<Void> handleMenuItemNotFound(
            MenuItemNotFoundException exception) {
        return ResponseEntity.notFound().build();
    }
}
