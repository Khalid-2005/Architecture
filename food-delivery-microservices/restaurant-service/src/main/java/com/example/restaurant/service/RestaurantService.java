package com.example.restaurant.service;

import com.example.restaurant.dto.MenuItemResponse;
import com.example.restaurant.exception.MenuItemNotFoundException;
import com.example.restaurant.model.MenuItem;
import com.example.restaurant.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

    private final MenuItemRepository repository;

    public RestaurantService(MenuItemRepository repository) {
        this.repository = repository;
    }

    public BigDecimal getPrice(String item) {
        return repository.findByNameIgnoreCaseAndActiveTrue(item.trim())
            .map(MenuItem::getPrice)
            .orElseThrow(() -> new MenuItemNotFoundException(item));
    }

    public List<MenuItemResponse> getMenu() {
        return repository.findAllByOrderByNameAsc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public MenuItemResponse updatePrice(String item, BigDecimal price) {
        MenuItem menuItem = repository.findByNameIgnoreCase(item.trim())
            .orElseGet(() -> new MenuItem(item, price));

        menuItem.updatePrice(price);
        menuItem.activate();

        return toResponse(repository.save(menuItem));
    }

    private MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
            item.getId(),
            item.getName(),
            item.getPrice(),
            item.isActive()
        );
    }
}
