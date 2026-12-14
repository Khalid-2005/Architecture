package com.example.orders.client;

import com.example.orders.exception.DishNotFoundException;
import com.example.orders.exception.RestaurantUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

import java.math.BigDecimal;

@Component
public class RestaurantClient {

    private final RestTemplate restTemplate;
    private final String restaurantServiceUrl;

    public RestaurantClient(
            RestTemplate restTemplate,
            @Value("${restaurant.service.url}") String restaurantServiceUrl) {
        this.restTemplate = restTemplate;
        this.restaurantServiceUrl = restaurantServiceUrl;
    }

    public BigDecimal getPrice(String item) {
        String url = restaurantServiceUrl + "/menu/price?item={item}";

        try {
            ResponseEntity<BigDecimal> response = restTemplate.getForEntity(
                url,
                BigDecimal.class,
                item
            );

            if (response.getBody() == null) {
                throw new DishNotFoundException(item);
            }

            return response.getBody();

        } catch (HttpClientErrorException.NotFound exception) {
            throw new DishNotFoundException(item);

        } catch (ResourceAccessException exception) {
            throw new RestaurantUnavailableException();

        } catch (RestClientResponseException exception) {
            throw new RestaurantUnavailableException();
        }
    }
}
