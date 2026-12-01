package org.example.payment;

import org.example.model.PaymentResult;

import java.math.BigDecimal;

public class BankTransferPayment extends PaymentMethod {
    private final String accountHolderName;
    private final String accountNumberIban;

    public BankTransferPayment(String accountHolderName, String accountNumberIban) {
        super("Bank Transfer Payment");
        this.accountHolderName = accountHolderName;
        this.accountNumberIban = accountNumberIban;
    }

    @Override
    public PaymentResult processPayment(BigDecimal amount) {
        if (accountHolderName == null || accountHolderName.isBlank()) {
            return new PaymentResult(false, "Invalid account holder name.");
        }
        // Format-only IBAN check (kept here for consistency with other PaymentMethod classes;
        if (accountNumberIban == null || accountNumberIban.isBlank() || !accountNumberIban.matches("^[A-Z]{2}\\d{2}[A-Z0-9]{11,30}$")) {
            return new PaymentResult(false, "Invalid account number.");
        }
        return new PaymentResult(true, "Paid " + amount + " using Bank Transfer");
    }
}
