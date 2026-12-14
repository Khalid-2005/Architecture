package com.example.restaurant.config;

import com.example.restaurant.model.MenuItem;
import com.example.restaurant.repository.MenuItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class MenuDataInitializer {

    @Bean
    CommandLineRunner seedMenu(MenuItemRepository repository) {
        return args -> {
            if (!repository.existsByNameIgnoreCase("pizza")) {
                repository.save(new MenuItem("pizza", new BigDecimal("120.00")));
            }

            if (!repository.existsByNameIgnoreCase("burger")) {
                repository.save(new MenuItem("burger", new BigDecimal("90.00")));
            }
        };
    }
}
