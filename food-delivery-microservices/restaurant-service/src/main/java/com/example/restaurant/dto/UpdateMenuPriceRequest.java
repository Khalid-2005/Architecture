package com.example.restaurant.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateMenuPriceRequest(
    @NotNull
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    BigDecimal price
) {
}
