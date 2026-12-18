package com.example.restaurant;

import org.springframework.stereotype.Service;
import java.util.Optional;

/** Restaurant team's business layer: answers menu price questions. */
@Service
public class MenuService {

    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public Optional<Double> priceOf(String item) {
        return menuRepository.findPrice(item);
    }
}
