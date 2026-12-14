package com.example.orders.service;

import com.example.orders.client.RestaurantClient;
import com.example.orders.dto.OrderResponse;
import com.example.orders.exception.DishNotFoundException;
import com.example.orders.exception.RestaurantUnavailableException;
import com.example.orders.model.FoodOrder;
import com.example.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final RestaurantClient restaurantClient;
    private final OrderRepository orderRepository;

    public OrderService(
            RestaurantClient restaurantClient,
            OrderRepository orderRepository) {
        this.restaurantClient = restaurantClient;
        this.orderRepository = orderRepository;
    }

    public String placeOrder(String customer, String item) {
        final BigDecimal price;

        try {
            // The Restaurant Service is the source of truth for menu prices.
            price = restaurantClient.getPrice(item);

        } catch (DishNotFoundException exception) {
            return "Error: not on the menu";

        } catch (RestaurantUnavailableException exception) {
            return "Error: restaurant service unavailable";
        }

        // Orders owns its order record and stores the price snapshot.
        orderRepository.save(new FoodOrder(customer, item, price));

        // Keep the original starter-code response format.
        return "Order for " + item + " costs " + price.doubleValue() + " EGP";
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(OrderResponse::from)
            .toList();
    }
}
