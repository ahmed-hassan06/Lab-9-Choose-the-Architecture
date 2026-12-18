package com.example.order;

import org.springframework.web.bind.annotation.*;

/**
 * Orders team's REST layer. Delegates to OrderService; holds no data itself.
 * Menu prices come from restaurant-service. Same contract as the original monolith's POST /orders.
 */
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        return orderService.checkout(customer, item);
    }
}
