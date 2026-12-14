package com.example.restaurant.service;

import com.example.restaurant.exception.MenuItemNotFoundException;
import com.example.restaurant.model.MenuItem;
import com.example.restaurant.repository.MenuItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private MenuItemRepository repository;

    @InjectMocks
    private RestaurantService service;

    @Test
    void returnsPriceForExistingMenuItem() {
        MenuItem pizza = new MenuItem("pizza", new BigDecimal("120.00"));
        when(repository.findByNameIgnoreCaseAndActiveTrue("pizza"))
            .thenReturn(Optional.of(pizza));

        assertEquals(new BigDecimal("120.00"), service.getPrice("pizza"));
    }

    @Test
    void throwsWhenMenuItemDoesNotExist() {
        when(repository.findByNameIgnoreCaseAndActiveTrue("sushi"))
            .thenReturn(Optional.empty());

        assertThrows(
            MenuItemNotFoundException.class,
            () -> service.getPrice("sushi")
        );
    }
}
