package org.example.menu;

import org.example.config.AppConfig;
import org.example.model.Order;
import org.example.model.OrderHistory;
import org.example.model.OrderItem;
import org.example.model.PaymentResult;
import org.example.payment.PaymentMethod;
import org.example.payment.PaymentMethodFactory;
import org.example.payment.PaymentProcessor;

import java.math.BigDecimal;
import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final PaymentProcessor paymentProcessor = new PaymentProcessor();
    private final OrderHistory orderHistory = new OrderHistory();

    private Order currentOrder;

    public void start() {
        AppConfig config = AppConfig.getInstance();
        System.out.println("Welcome to " + config.getApplicationName());

        boolean running = true;
        while (running) {
            printMenu();

            int option = readInt("Please select an option: ");

            switch (option) {
                case 1 -> createOrder();
                case 2 -> addItem();
                case 3 -> viewOrder();
                case 4 -> payOrder();
                case 5 -> viewOrderHistory();
                case 0 -> running = false;
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void createOrder() {
        String customerName = readNonBlank("Enter customer name: ");

        currentOrder = Order.builder()
                .customerName(customerName)
                .build();
        System.out.println("Order created for " + customerName);
    }

    private void addItem() {
        if (checkOrderExistence(currentOrder, "Please create an order!")) {
            return;
        }
        if (currentOrder.isPaid()) {
            System.out.println("Order already paid.");
            return;
        }

        String itemName = readNonBlank("Enter item name: ");

        BigDecimal price = readBigDecimal("Price:");

        int quantity = readInt("Quantity:");

        if (price.compareTo(BigDecimal.ZERO) <= 0 || quantity <= 0) {
            System.out.println("Invalid price or quantity , price and quantity must be greater than 0");
            return;
        }
        currentOrder.addItem(new OrderItem(itemName, price, quantity));
        System.out.println("Item added to order");
    }

    private void viewOrderHistory() {
        if (orderHistory.checkIfEmpty()) {
            System.out.println("There are no orders in the history.");
            return;
        }
        for (Order order : orderHistory.getOrders()) {
            System.out.println("Name: " + order.getCustomerName()
                    + " | Status: " + order.getStatus()
                    + " | Items amount: " + order.getItems().size()
                    + " | Total: " + order.calculateTotal());
        }
    }

    private void viewOrder() {
        if (checkOrderExistence(currentOrder, "No order has been added!")) {
            return;
        }

        System.out.println("Customer: " + currentOrder.getCustomerName());
        System.out.println("Status: " + currentOrder.getStatus());
        System.out.println("Items:");

        for (OrderItem item : currentOrder.getItems()) {
            System.out.println("- " + item);
        }

        System.out.println("Total: " + currentOrder.calculateTotal());
    }


    private void payOrder() {
        if (checkOrderExistence(currentOrder, "No order has been added!")) {
            return;
        }
        System.out.println("""
                Select payment method:
                1. Credit Card
                2. PayPal
                3. Gift Card
                4. Bank Transfer
                """);
        int option = readInt("Payment Method: ");

        PaymentMethod paymentMethod = switch (option) {
            case 1 -> createCreditCardPayment();
            case 2 -> createPaypalPayment();
            case 3 -> createGiftCardPayment();
            case 4 -> createBankTransferPayment();
            default -> null;
        };

        if (paymentMethod == null) {
            System.out.println("Invalid payment method");
            return;
        }

        PaymentResult result = paymentProcessor.process(currentOrder, paymentMethod);
        System.out.println(result.getMessage());

        if (result.isSuccessful()) {
            orderHistory.addOrder(currentOrder);
        }
    }

    private PaymentMethod createCreditCardPayment() {
        System.out.println("Card number:");
        String cardNumber = scanner.nextLine();

        System.out.println("Card holder name:");
        String cardHolderName = scanner.nextLine();

        return PaymentMethodFactory.createCreditCardPayment(cardNumber, cardHolderName);
    }

    private PaymentMethod createPaypalPayment() {
        System.out.println("Please enter email:");
        String email = scanner.nextLine();

        return PaymentMethodFactory.createPayPalPayment(email);
    }

    private PaymentMethod createGiftCardPayment() {
        String code = readNonBlank("Please enter code:");

        BigDecimal balance = readBigDecimal("Gift card balance:");

        return PaymentMethodFactory.createGiftCardPayment(code, balance);
    }

    private PaymentMethod createBankTransferPayment() {
        String accountHolderName = readNonBlank("Please enter account holder name:");

        String accountNumberIban = readNonBlank("Please enter account number iban:");

        return PaymentMethodFactory.createBankTransferPayment(accountHolderName, accountNumberIban);
    }

    private void printMenu() {
        System.out.println("""
                1. Create order
                2. Add item to order
                3. View order
                4. Pay order
                5. View order history
                0. Exit
                """);
    }

    private boolean checkOrderExistence(Order currentOrder, String message) {
        if (currentOrder == null) {
            System.out.println(message);
            return true;
        }
        return false;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please enter a number.");
                continue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please enter a number.");
                continue;
            }
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid decimal number.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isBlank()) {
                System.out.println("Field cannot be blank");
            } else {
                return input;
            }
        }
    }
}
