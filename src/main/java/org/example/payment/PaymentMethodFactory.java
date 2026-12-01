package org.example.payment;

import java.math.BigDecimal;

public class PaymentMethodFactory {
    private PaymentMethodFactory() {
    }

    public static PaymentMethod createCreditCardPayment(String cardNumber, String cardHolderName) {
        return new CreditCardPayment(cardNumber, cardHolderName);
    }

    public static PaymentMethod createPayPalPayment(String email) {
        return new PaypalPayment(email);
    }

    public static PaymentMethod createGiftCardPayment(String code, BigDecimal balance) {
        return new GiftCardPayment(code, balance);
    }

    public static PaymentMethod createBankTransferPayment(String accountHolderName, String accountNumberIban) {
        return new BankTransferPayment(accountHolderName, accountNumberIban);
    }
}
