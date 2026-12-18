package com.example.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

/**
 * Orders team's business layer: checkout, including the call to restaurant-service
 * for the current price. Same behaviour as the original monolith's POST /orders.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final String restaurantUrl;

    public OrderService(OrderRepository orderRepository,
                        RestTemplate restTemplate,
                        @Value("${restaurant.url}") String restaurantUrl) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
        this.restaurantUrl = restaurantUrl;
    }

    /** Returns the same checkout message the monolith returned. */
    public String checkout(String customer, String item) {
        Double price = lookupPrice(item);
        if (price == null) return "Error: not on the menu";
        orderRepository.save(new OrderRepository.Order(customer, item, price));
        return "Order for " + item + " costs " + price + " EGP";
    }

    private Double lookupPrice(String item) {
        try {
            // restaurant-service answers 200 with an empty body for an item that is not on the menu
            return restTemplate.getForObject(
                    restaurantUrl + "/menu/price?item={item}", Double.class, item);
        } catch (HttpClientErrorException.NotFound e) {
            return null; // unknown item, if restaurant-service ever answers 404 instead
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Menu unavailable", e);
        }
    }
}
