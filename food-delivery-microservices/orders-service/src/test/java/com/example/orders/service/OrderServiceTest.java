package com.example.orders.service;

import com.example.orders.client.RestaurantClient;
import com.example.orders.exception.DishNotFoundException;
import com.example.orders.exception.RestaurantUnavailableException;
import com.example.orders.model.FoodOrder;
import com.example.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private RestaurantClient restaurantClient;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placesOrderUsingRestaurantPriceAndSavesPriceSnapshot() {
        when(restaurantClient.getPrice("pizza"))
            .thenReturn(new BigDecimal("120.00"));

        when(orderRepository.save(any(FoodOrder.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        String result = orderService.placeOrder("Ahmed", "pizza");

        assertEquals("Order for pizza costs 120.0 EGP", result);

        ArgumentCaptor<FoodOrder> captor =
            ArgumentCaptor.forClass(FoodOrder.class);

        verify(orderRepository).save(captor.capture());

        FoodOrder savedOrder = captor.getValue();
        assertEquals("Ahmed", savedOrder.getCustomer());
        assertEquals("pizza", savedOrder.getItem());
        assertEquals(new BigDecimal("120.00"), savedOrder.getPrice());
    }

    @Test
    void doesNotSaveOrderWhenDishIsNotOnMenu() {
        when(restaurantClient.getPrice("sushi"))
            .thenThrow(new DishNotFoundException("sushi"));

        String result = orderService.placeOrder("Ahmed", "sushi");

        assertEquals("Error: not on the menu", result);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void doesNotSaveOrderWhenRestaurantServiceIsUnavailable() {
        when(restaurantClient.getPrice("pizza"))
            .thenThrow(new RestaurantUnavailableException());

        String result = orderService.placeOrder("Ahmed", "pizza");

        assertEquals("Error: restaurant service unavailable", result);
        verifyNoInteractions(orderRepository);
    }
}
