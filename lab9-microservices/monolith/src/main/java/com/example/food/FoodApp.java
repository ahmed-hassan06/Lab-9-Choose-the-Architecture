package com.example.food;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
public class FoodApp {
    public static void main(String[] args) {
        SpringApplication.run(FoodApp.class, args);
    }
}

@RestController
class FoodController {
    private final Map<String, Double> menuPrices =
            new HashMap<>(Map.of("pizza", 120.0, "burger", 90.0));
    private final List<String> orders = new ArrayList<>();

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        return menuPrices.get(item);
    }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        if (!menuPrices.containsKey(item)) return "Error: not on the menu";
        double price = menuPrices.get(item);
        orders.add(customer + ":" + item);
        return "Order for " + item + " costs " + price + " EGP";
    }
}
