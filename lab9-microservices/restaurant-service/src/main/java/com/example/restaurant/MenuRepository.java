package com.example.restaurant;

import org.springframework.stereotype.Repository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Restaurant team's data owner: the only place menu prices live.
 * In a production version this would be a database, not an in-memory map.
 */
@Repository
public class MenuRepository {

    private final Map<String, Double> prices =
            new HashMap<>(Map.of("pizza", 120.0, "burger", 90.0));

    public Optional<Double> findPrice(String item) {
        return Optional.ofNullable(prices.get(item));
    }
}
