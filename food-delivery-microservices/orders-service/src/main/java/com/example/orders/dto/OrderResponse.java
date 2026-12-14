package com.example.orders.dto;

import com.example.orders.model.FoodOrder;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
    Long id,
    String customer,
    String item,
    BigDecimal price,
    Instant createdAt
) {
    public static OrderResponse from(FoodOrder order) {
        return new OrderResponse(
            order.getId(),
            order.getCustomer(),
            order.getItem(),
            order.getPrice(),
            order.getCreatedAt()
        );
    }
}
