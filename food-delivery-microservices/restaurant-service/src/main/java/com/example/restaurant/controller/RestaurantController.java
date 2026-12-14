package com.example.restaurant.controller;

import com.example.restaurant.dto.MenuItemResponse;
import com.example.restaurant.dto.UpdateMenuPriceRequest;
import com.example.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping("/menu")
    public List<MenuItemResponse> menu() {
        return restaurantService.getMenu();
    }

    @GetMapping("/menu/price")
    public BigDecimal price(@RequestParam String item) {
        return restaurantService.getPrice(item);
    }

    // Restaurant team owns menu and price changes.
    // PUT creates the item if it does not exist, or updates its price if it does.
    @PutMapping("/menu/{item}/price")
    public ResponseEntity<MenuItemResponse> updatePrice(
            @PathVariable String item,
            @Valid @RequestBody UpdateMenuPriceRequest request) {

        return ResponseEntity.ok(
            restaurantService.updatePrice(item, request.price())
        );
    }
}
