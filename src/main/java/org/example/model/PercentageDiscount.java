package org.example.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PercentageDiscount extends Discount {
    private final double percentage;

    public PercentageDiscount(String code, double percentage) {
        super(code);
        this.percentage = percentage;
    }

    @Override
    public BigDecimal apply(BigDecimal originalAmount) {
        return originalAmount.subtract(originalAmount.multiply(BigDecimal.valueOf(percentage)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }
}
