package com.example.restaurant.dto;

import java.math.BigDecimal;

public record MenuItemResponse(
    Long id,
    String name,
    BigDecimal price,
    boolean active
) {
}
