package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private Discount discount = new NoDiscount();

    public Order(Builder builder) {
        this.customerName = builder.customerName;
        this.items = new ArrayList<>(builder.items);
        this.status = OrderStatus.NEW;
    }

    public void addItem(OrderItem item) {
        if (OrderStatus.PAID.equals(status)) {
            System.out.println("Order already paid.");
        } else {
            items.add(item);
        }
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.calculateTotal();
        }
        return discount.apply(total);
    }

    public void markAsPaid() {
        if (items.isEmpty()) {
            System.out.println("Order has no items.");
        } else {
            this.status = OrderStatus.PAID;
        }
    }

    public void applyDiscount(Discount discount) {
        this.discount = discount;
    }

    public boolean isPaid() {
        return this.status == OrderStatus.PAID;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String customerName;
        private final List<OrderItem> items = new ArrayList<>();

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder addItem(OrderItem item) {
            this.items.add(item);
            return this;
        }

        public Order build() {
            if (customerName == null || customerName.isBlank()) {
                throw new IllegalArgumentException("Invalid customer name.");
            } else {
                return new Order(this);
            }
        }
    }
}
