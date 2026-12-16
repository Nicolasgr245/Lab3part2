
package org.sky.service;

import org.sky.service.billing.Billing;
import org.sky.service.exception.*;
import org.sky.service.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.sky.service.service.FakeDataGenerator;
import java.util.Scanner;
import java.util.List;
import org.sky.service.service.FakeDataGenerator;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Billing billing = new Billing();

    public static void main(String[] args) {

        if (args.length == 0 || args[0].equalsIgnoreCase("--demo")) {
            runAutomaticDemo();
            return;
        }

        // Interactive mode
        if (!args[0].equalsIgnoreCase("--interactive")) {
            System.out.println("Use --demo or --interactive");
            return;
        }

        while (true) {

            showMenu();

            int option = readInt("Choose an option: ");

            switch (option) {
                case 1 -> registerSubscription();
                case 2 -> addPromoCode();
                case 3 -> addFunds();
                case 4 -> processPayment();
                case 5 -> viewSubscription();
                case 6 -> generateFakeUsers();
                case 7 -> showStatistics();

                case 0 -> {
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                }

                default -> System.out.println("Invalid option!");
            }
        }
    }

    private static void showMenu() {

        System.out.println("\nMAIN MENU");
        System.out.println("1. Register subscription");
        System.out.println("2. Add promo code");
        System.out.println("3. Add funds");
        System.out.println("4. Process payment");
        System.out.println("5. View subscription");
        System.out.println("6. Generate 50 random users");
        System.out.println("7. View statistics (Stream API)");
        System.out.println("0. Exit");
    }

    private static void registerSubscription() {

        System.out.println("\nREGISTER SUBSCRIPTION");

        System.out.println("1. Individual");
        System.out.println("2. Corporate");

        int type = readInt("Subscription type: ");

        if (type != 1 && type != 2) {
            System.out.println("Invalid subscription type!");
            return;
        }

        String email = readText("Email: ");
        String name = readText("Owner name: ");
        String plan = readText("Plan name: ");
        double price = readDouble("Monthly price (RUB): ");

        try {

            Subscription sub;

            if (type == 1) {

                sub = new UserSubscription(name, price, plan);

            } else {

                int users = readInt("Number of users: ");

                sub = new CorporateSubscription(name, price, plan, users);
            }

            billing.registerSubscription(email, sub);

            System.out.println("Subscription registered successfully!");

        } catch (InvalidSubscriptionException |
                 InvalidEmailException |
                 DuplicateSubscriptionException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addPromoCode() {

        System.out.println("\nADD PROMO CODE");

        String email = readText("Email: ");

        try {

            Subscription sub = billing.getSubscriptionByEmail(email);

            String code = readText("Promo code: ");
            double discount = readDouble("Discount (%): ");
            LocalDate expiration = readDate("Expiration date (YYYY-MM-DD): ");

            PromoCode promo = new PromoCode(
                    code, discount, expiration
            );

            sub.addPromo(promo);

            System.out.println("Promo code added successfully!");

        } catch (SubscriptionNotFoundException |
                 InvalidEmailException |
                 InvalidPromoCodeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addFunds() {

        System.out.println("\nADD FUNDS");

        String email = readText("Email: ");
        double amount = readDouble("Amount (RUB): ");

        try {

            billing.addFunds(email, amount);

            System.out.println("Balance updated successfully!");

        } catch (SubscriptionNotFoundException |
                 InvalidEmailException |
                 IllegalArgumentException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void processPayment() {

        System.out.println("\nPROCESS PAYMENT");

        String email = readText("Email: ");

        try {
            billing.processPaymentByEmail(email);

            System.out.println("Payment completed!");

        } catch (SubscriptionNotFoundException |
                 InsufficientFundsException |
                 PromoCodeExpiredException |
                 InvalidEmailException e) {

            System.out.println("Error: " + e.getMessage());

        } finally {
            System.out.println("Payment operation finished.");
        }
    }


    private static void viewSubscription() {

        System.out.println("\nVIEW SUBSCRIPTION");

        String email = readText("Email: ");

        try {

            Subscription sub = billing.getSubscriptionByEmail(email);

            System.out.println("Owner: " + sub.getOwnerName());
            System.out.println("Plan: " + sub.getPlanName());
            System.out.println("Base price: " +
                    sub.getBaseMonthlyPrice() + " RUB");

            if (sub instanceof CorporateSubscription company) {
                System.out.println("Users: " + company.getUsersCount());
            }

            System.out.println("Promo codes:");

            if (sub.getAppliedPromos().isEmpty()) {
                System.out.println("No promo codes");
            }

            for (PromoCode promo : sub.getAppliedPromos()) {
                System.out.println(
                        promo.getCode() + " - "
                                + promo.getDiscountPercent() + "%"
                                + " (expires " + promo.getExpirationDate() + ")"
                );
            }

            System.out.println("Final price: " +
                    sub.calculateBillingPrice() + " RUB");

            System.out.println("Balance: " +
                    billing.getBalance(email) + " RUB");

        } catch (SubscriptionNotFoundException |
                 PromoCodeExpiredException |
                 InvalidEmailException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void generateFakeUsers() {

        System.out.println("\nGENERATE USERS");

        FakeDataGenerator generator = new FakeDataGenerator();

        try {
            int generated = generator.generateUsers(billing, 50);

            System.out.println("Successfully registered "
                    + generated + " users!");

        } catch (IllegalStateException e) {
            System.out.println("Generation error: " + e.getMessage());
        }
    }


    private static void showStatistics() {

        System.out.println("\nSKYSERVICE STATISTICS");

        try {
            double totalRevenue = billing.calculateTotalRevenue();

            System.out.println("Total subscription value: "
                    + totalRevenue + " RUB");

            System.out.println("\nSUBSCRIPTIONS BY PLAN:");

            System.out.println("BASIC: "
                    + billing.countSubscriptionsByPlan("BASIC"));

            System.out.println("PREMIUM: "
                    + billing.countSubscriptionsByPlan("PREMIUM"));

            System.out.println("BUSINESS: "
                    + billing.countSubscriptionsByPlan("BUSINESS"));

            System.out.println("\nVIP CLIENT SEARCH");

            double minimumPrice = readDouble(
                    "Enter minimum subscription price (RUB): ");

            List<Subscription> vipClients =
                    billing.findVipClients(minimumPrice);

            System.out.println("\nVIP clients found: " + vipClients.size());

            if (vipClients.isEmpty()) {
                System.out.println("No VIP clients found.");
            }

            for (Subscription sub : vipClients) {
                System.out.println(
                        sub.getOwnerName()
                                + " | Plan: " + sub.getPlanName()
                                + " | Price: " + sub.calculateBillingPrice()
                                + " RUB"
                );
            }

        } catch (PromoCodeExpiredException |
                 IllegalStateException |
                 IllegalArgumentException e) {

            System.out.println("Statistics error: " + e.getMessage());
        }
    }


    private static void runAutomaticDemo() {

        System.out.println("AUTOMATIC");

        Billing demoBilling = new Billing();
        FakeDataGenerator generator = new FakeDataGenerator();

        // Generate 50 users
        int generated = generator.generateUsers(demoBilling, 50);

        // Stream API statistics
        System.out.println("\nSTREAM API STATISTICS");

        System.out.println("Generated users: " + generated);

        System.out.println("Total subscription value: "
                + demoBilling.calculateTotalRevenue() + " RUB");

        System.out.println("BASIC: "
                + demoBilling.countSubscriptionsByPlan("BASIC"));

        System.out.println("PREMIUM: "
                + demoBilling.countSubscriptionsByPlan("PREMIUM"));

        System.out.println("BUSINESS: "
                + demoBilling.countSubscriptionsByPlan("BUSINESS"));

        System.out.println("VIP clients (> 600 RUB): "
                + demoBilling.findVipClients(600).size());

        System.out.println("\n===== DEMO COMPLETED =====");
    }


    private static String readText(String message) {

        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static int readInt(String message) {

        while (true) {

            try {

                System.out.print(message);
                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid integer!");
            }
        }
    }

    private static double readDouble(String message) {

        while (true) {

            try {

                System.out.print(message);

                String input = scanner.nextLine().trim();
                double value = Double.parseDouble(
                        input.replace(',', '.')
                );

                if (!Double.isFinite(value)) {
                    System.out.println("Please enter a finite number!");
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number!");
            }
        }
    }

    private static LocalDate readDate(String message) {

        while (true) {

            try {

                System.out.print(message);
                return LocalDate.parse(scanner.nextLine().trim());

            } catch (DateTimeParseException e) {

                System.out.println("Invalid date! Use YYYY-MM-DD.");
            }
        }
    }
}
