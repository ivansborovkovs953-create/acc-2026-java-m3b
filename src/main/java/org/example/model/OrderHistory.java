package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class OrderHistory {
    private final List<Order> orders = new ArrayList<>();

    public void addOrder(Order order) {
        if (order == null) {
            System.out.println("Order cannot be null.");
            return;
        }
        orders.add(order);
    }

    public List<Order> getOrders() {
        return List.copyOf(orders);
    }

    public boolean checkIfEmpty() {
        return orders.isEmpty();
    }
}
