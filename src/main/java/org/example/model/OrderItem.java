package org.example.model;

import java.math.BigDecimal;

public class OrderItem {
    private final String name;
    private final BigDecimal price;
    private final int quantity;

    public OrderItem(String name, BigDecimal price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public BigDecimal calculateTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return name + " x" + quantity + " = " + calculateTotal();
    }
}
