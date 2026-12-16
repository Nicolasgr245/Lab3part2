
package org.sky.service.service;

import net.datafaker.Faker;

import org.sky.service.billing.Billing;
import org.sky.service.exception.DuplicateSubscriptionException;
import org.sky.service.exception.InvalidEmailException;
import org.sky.service.model.PromoCode;
import org.sky.service.model.UserSubscription;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class FakeDataGenerator {

    private final Faker faker = new Faker(Locale.US);
    private final Random random = new Random();

    public int generateUsers(Billing billing, int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        String[] plans = {"BASIC", "PREMIUM", "BUSINESS"};
        double[] prices = {500, 750, 1000};

        Set<String> usedEmails = new HashSet<>();

        int created = 0;
        int attempts = 0;

        System.out.println("\nGENERATING FAKE USERS...");

        while (created < amount && attempts < amount * 30) {

            attempts++;

            String name = faker.name().fullName();

            String email = faker.internet()
                    .emailAddress()
                    .toLowerCase(Locale.ROOT);

            if (!usedEmails.add(email)) {
                continue;
            }

            int planIndex = random.nextInt(plans.length);

            UserSubscription subscription = new UserSubscription(
                    name,
                    prices[planIndex],
                    plans[planIndex]
            );

            // Each user gets 1 to 3 random promos
            int promoCount = 1 + random.nextInt(3);

            for (int i = 0; i < promoCount; i++) {

                int discount = 5 + random.nextInt(4) * 5;

                String promoCode = "AUTO" + created + "_" + i;

                LocalDate expiration = LocalDate.now()
                        .plusMonths(1 + random.nextInt(24));

                subscription.addPromo(
                        new PromoCode(
                                promoCode,
                                discount,
                                expiration
                        )
                );
            }

            try {
                billing.registerSubscription(email, subscription);
                created++;

            } catch (DuplicateSubscriptionException |
                     InvalidEmailException e) {

                // Invalid or duplicate email: try another user
                System.out.println("Skipped: " + e.getMessage());
            }
        }

        if (created < amount) {
            throw new IllegalStateException(
                    "Could not generate enough unique users");
        }

        System.out.println("\nGeneration completed!");
        System.out.println("Total users generated: " + created);

        return created;
    }
}
