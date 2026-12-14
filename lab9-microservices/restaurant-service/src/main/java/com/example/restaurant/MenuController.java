package com.example.restaurant;

import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * Restaurant team's service. Owns menu and price data.
 * Same contract as the original monolith's GET /menu/price.
 */
@RestController
public class MenuController {

    private final Map<String, Double> menuPrices =
            new HashMap<>(Map.of("pizza", 120.0, "burger", 90.0));

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        return menuPrices.get(item);
    }
}
