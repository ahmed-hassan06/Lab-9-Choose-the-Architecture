package com.example.order;

import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Orders team's data owner: the only place orders live.
 * In a production version this would be a database, not an in-memory list.
 */
@Repository
public class OrderRepository {

    public record Order(String customer, String item, double price) {}

    private final List<Order> orders = new CopyOnWriteArrayList<>();

    public void save(Order order) {
        orders.add(order);
    }

    public List<Order> findAll() {
        return List.copyOf(orders);
    }
}
