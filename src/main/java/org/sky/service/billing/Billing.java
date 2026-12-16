
package org.sky.service.billing;

import org.sky.service.model.Subscription;
import org.sky.service.exception.*;
import org.sky.service.service.EmailNotification;
import org.sky.service.service.NotificationService;

import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class Billing {

    private final Map<String, Subscription> database = new HashMap<>();
    private final Map<String, Double> balances = new HashMap<>();

    private final NotificationService notificationService;

    public Billing() {
        this(new EmailNotification());
    }

    public Billing(NotificationService notificationService) {
        this.notificationService = Objects.requireNonNull(notificationService);
    }

    // Validate and normalize email
    private String validateEmail(String email) {

        if (email == null ||
                !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            throw new InvalidEmailException("Invalid email: " + email);
        }

        return email.toLowerCase(Locale.ROOT);
    }

    // Register a subscription
    public void registerSubscription(String email, Subscription sub)
            throws DuplicateSubscriptionException {

        email = validateEmail(email);

        if (sub == null) {
            throw new IllegalArgumentException("Subscription cannot be null");
        }

        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException("Email already registered: " + email);
        }

        database.put(email, sub);
        balances.put(email, 0.0);

        System.out.println("Subscription registered: " + email);
    }

    // Add money to an account
    public void addFunds(String email, double amount)
            throws SubscriptionNotFoundException {

        email = validateEmail(email);

        if (!database.containsKey(email)) {
            throw new SubscriptionNotFoundException("Subscription not found: " + email);
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        double newBalance = balances.get(email) + amount;
        balances.put(email, newBalance);
        System.out.println("Funds added: " + amount + " RUB");
    }

    // Process payment
    public void processPaymentByEmail(String email)
            throws SubscriptionNotFoundException,
            InsufficientFundsException,
            PromoCodeExpiredException {

        email = validateEmail(email);

        Subscription sub = database.get(email);

        if (sub == null) {
            throw new SubscriptionNotFoundException("Subscription not found: " + email);
        }

        double price = sub.calculateBillingPrice();
        double balance = balances.get(email);

        if (balance < price) {
            throw new InsufficientFundsException("Insufficient funds. Required: " + price + " RUB. Available: " + balance + " RUB");
        }

        balances.put(email, balance - price);
        System.out.println("Payment successful: " + price + " RUB");
        notificationService.sendNotification(email, "Payment completed for plan: " + sub.getPlanName());
    }

    // Get account balance
    public double getBalance(String email)
            throws SubscriptionNotFoundException {

        email = validateEmail(email);

        if (!database.containsKey(email)) {
            throw new SubscriptionNotFoundException("Subscription not found: " + email);
        }

        return balances.get(email);
    }


    public Subscription getSubscriptionByEmail(String email)
            throws SubscriptionNotFoundException {

        email = validateEmail(email);

        Subscription sub = database.get(email);

        if (sub == null) {
            throw new SubscriptionNotFoundException(
                    "Subscription not found: " + email);
        }

        return sub;
    }


    // Find VIP clients using Stream API
    public List<Subscription> findVipClients(double minimumPrice) {

        if (!Double.isFinite(minimumPrice) || minimumPrice < 0) {
            throw new IllegalArgumentException("Invalid minimum price");
        }

        return database.values()
                .stream()
                .filter(sub -> calculatePriceForAnalytics(sub) > minimumPrice)
                .toList();
    }

    // Calculate total subscription value
    public double calculateTotalRevenue() {

        return database.values()
                .stream()
                .mapToDouble(this::calculatePriceForAnalytics)
                .sum();
    }

    // Count subscriptions by plan
    public long countSubscriptionsByPlan(String planName) {

        if (planName == null || planName.isBlank()) {
            throw new IllegalArgumentException("Invalid plan name");
        }

        return database.values()
                .stream()
                .filter(sub -> sub.getPlanName()
                        .equalsIgnoreCase(planName.trim()))
                .count();
    }

    // Helper method to handle expired promo codes
    private double calculatePriceForAnalytics(Subscription sub) {

        try {
            return sub.calculateBillingPrice();

        } catch (PromoCodeExpiredException e) {
            throw new IllegalStateException(
                    "Cannot calculate price for "
                            + sub.getOwnerName() + ": " + e.getMessage(), e);
        }
    }

}
