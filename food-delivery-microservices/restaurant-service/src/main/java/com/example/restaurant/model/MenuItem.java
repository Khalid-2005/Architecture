package com.example.restaurant.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Locale;

@Entity
@Table(
    name = "menu_items",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_menu_item_name",
        columnNames = "name"
    )
)
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean active = true;

    protected MenuItem() {
    }

    public MenuItem(String name, BigDecimal price) {
        this.name = normalize(name);
        this.price = price;
        this.active = true;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public void updatePrice(BigDecimal price) {
        this.price = price;
    }

    public void activate() {
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }
}
