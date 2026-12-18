package com.example.restaurant;

import org.springframework.web.bind.annotation.*;

/**
 * Restaurant team's REST layer. Delegates to MenuService; holds no data itself.
 * Same contract as the original monolith's GET /menu/price.
 */
@RestController
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        // Starter parity: an unknown item answers 200 with an empty body.
        return menuService.priceOf(item).orElse(null);
    }
}
