package com.example.orders.controller;

import com.example.orders.dto.OrderResponse;
import com.example.orders.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public String order(
            @RequestParam String customer,
            @RequestParam String item) {
        return orderService.placeOrder(customer, item);
    }

    // Added for demonstration and validation of Orders Database ownership.
    @GetMapping("/orders")
    public List<OrderResponse> orders() {
        return orderService.getOrders();
    }
}
