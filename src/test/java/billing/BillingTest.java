
package org.sky.service.billing;

import org.junit.jupiter.api.Test;

import org.sky.service.exception.*;
import org.sky.service.model.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BillingTest {

    // TEST 1: Individual subscription price
    @Test
    void testIndividualPrice() throws Exception {

        // Arrange
        UserSubscription sub =
                new UserSubscription("Nicolas", 500, "BASIC");

        LocalDate expiration = LocalDate.now().plusDays(30);

        sub.addPromo(new PromoCode("SAVE10", 10, expiration));
        sub.addPromo(new PromoCode("EXTRA5", 5, expiration));

        // Act
        double price = sub.calculateBillingPrice();

        // Assert
        assertEquals(427.5, price, 0.001);
    }

    // TEST 2: Corporate subscription price
    @Test
    void testCorporatePrice() throws Exception {

        // Arrange
        CorporateSubscription sub =
                new CorporateSubscription("Company", 500, "BUSINESS", 10);

        LocalDate expiration = LocalDate.now().plusDays(30);

        sub.addPromo(new PromoCode("BIZ20", 20, expiration));
        sub.addPromo(new PromoCode("CORP5", 5, expiration));

        // Act
        double price = sub.calculateBillingPrice();

        // Assert
        assertEquals(3800.0, price, 0.001);
    }

    // TEST 3: Negative subscription price
    @Test
    void testInvalidSubscription() {

        assertThrows(InvalidSubscriptionException.class, () -> {
            new UserSubscription("Test", -500, "BASIC");
        });
    }

    // TEST 4: Subscription not found
    @Test
    void testSubscriptionNotFound() {

        Billing billing = new Billing();

        assertThrows(SubscriptionNotFoundException.class, () -> {
            billing.processPaymentByEmail("fake@mail.com");
        });
    }

    // TEST 5: VIP filtering with Stream API
    @Test
    void testFindVipClients() throws Exception {

        // Arrange
        Billing billing = new Billing();

        UserSubscription basic =
                new UserSubscription("Basic User", 500, "BASIC");

        UserSubscription premium =
                new UserSubscription("Premium User", 750, "PREMIUM");

        UserSubscription business =
                new UserSubscription("Business User", 1000, "BUSINESS");

        billing.registerSubscription("basic@mail.com", basic);
        billing.registerSubscription("premium@mail.com", premium);
        billing.registerSubscription("business@mail.com", business);

        // Act
        List<Subscription> vipClients = billing.findVipClients(600);

        // Assert
        assertEquals(2, vipClients.size());
        assertFalse(vipClients.contains(basic));
        assertTrue(vipClients.contains(premium));
        assertTrue(vipClients.contains(business));
    }

    // TEST 6: Total subscription value
    @Test
    void testTotalRevenue() throws Exception {

        // Arrange
        Billing billing = new Billing();

        UserSubscription sub1 =
                new UserSubscription("User One", 500, "BASIC");

        UserSubscription sub2 =
                new UserSubscription("User Two", 1000, "PREMIUM");

        sub2.addPromo(new PromoCode(
                "SALE10", 10, LocalDate.now().plusDays(30)
        ));

        billing.registerSubscription("one@mail.com", sub1);
        billing.registerSubscription("two@mail.com", sub2);

        // Act
        double total = billing.calculateTotalRevenue();

        // Assert
        assertEquals(1400.0, total, 0.001);
    }

    // TEST 7: Count subscriptions by plan
    @Test
    void testCountByPlan() throws Exception {

        Billing billing = new Billing();

        billing.registerSubscription(
                "one@mail.com",
                new UserSubscription("One", 500, "BASIC")
        );

        billing.registerSubscription(
                "two@mail.com",
                new UserSubscription("Two", 750, "PREMIUM")
        );

        billing.registerSubscription(
                "three@mail.com",
                new UserSubscription("Three", 750, "PREMIUM")
        );

        long count = billing.countSubscriptionsByPlan("PREMIUM");

        assertEquals(2, count);
    }

    // TEST 8: Duplicate email
    @Test
    void testDuplicateEmail() throws Exception {

        Billing billing = new Billing();

        billing.registerSubscription(
                "same@mail.com",
                new UserSubscription("User One", 500, "BASIC")
        );

        assertThrows(DuplicateSubscriptionException.class, () -> {
            billing.registerSubscription(
                    "same@mail.com",
                    new UserSubscription("User Two", 750, "PREMIUM")
            );
        });
    }

    // TEST 9: Expired promo code
    @Test
    void testExpiredPromoCode() {

        UserSubscription sub =
                new UserSubscription("Test", 500, "BASIC");

        sub.addPromo(new PromoCode(
                "OLD10", 10, LocalDate.now().minusDays(1)
        ));

        assertThrows(PromoCodeExpiredException.class, () -> {
            sub.calculateBillingPrice();
        });
    }
}
