package com.example.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Orders team's service. Owns checkout and order handling.
 * Same contract as the original monolith's POST /orders.
 * Menu prices are no longer held here: they come from restaurant-service.
 */
@RestController
public class OrderController {

    private final List<String> orders = new CopyOnWriteArrayList<>();
    private final RestTemplate restTemplate;
    private final String restaurantUrl;

    public OrderController(RestTemplate restTemplate,
                           @Value("${restaurant.url}") String restaurantUrl) {
        this.restTemplate = restTemplate;
        this.restaurantUrl = restaurantUrl;
    }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        Double price = lookupPrice(item);
        if (price == null) return "Error: not on the menu";
        orders.add(customer + ":" + item);
        return "Order for " + item + " costs " + price + " EGP";
    }

    private Double lookupPrice(String item) {
        // restaurant-service answers with an empty body for an item that is not on the menu
        try {
            return restTemplate.getForObject(
                    restaurantUrl + "/menu/price?item={item}", Double.class, item);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Menu unavailable", e);
        }
    }
}
