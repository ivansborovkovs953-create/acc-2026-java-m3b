package org.example.model;

import lombok.Getter;
import org.example.config.AppConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Order {
    @Getter
    private final String customerName;
    private final List<OrderItem> items;
    @Getter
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

    public BigDecimal calculateTotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            subtotal = subtotal.add(item.calculateTotal());
        }
        BigDecimal discountedTotal = discount.apply(subtotal);
        BigDecimal taxRate = BigDecimal.valueOf(AppConfig.getInstance().getTaxRate());
        BigDecimal taxAmount = discountedTotal.multiply(taxRate);
        return discountedTotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);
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
