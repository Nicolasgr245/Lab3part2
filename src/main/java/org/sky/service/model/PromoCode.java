
package org.sky.service.model;

import lombok.Getter;
import lombok.ToString;

import org.sky.service.exception.InvalidPromoCodeException;
import org.sky.service.exception.PromoCodeExpiredException;

import java.time.LocalDate;

@Getter
@ToString
public class PromoCode {

    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent,
                     LocalDate expirationDate) {

        if (code == null || !code.matches("[a-zA-Z0-9_-]+")) {
            throw new InvalidPromoCodeException("Invalid promo code");
        }

        if (!Double.isFinite(discountPercent)
                || discountPercent < 0 || discountPercent > 100) {
            throw new InvalidPromoCodeException(
                    "Discount must be between 0 and 100");
        }

        if (expirationDate == null) {
            throw new InvalidPromoCodeException(
                    "Expiration date cannot be null");
        }

        this.code = code;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    public double applyDiscount(double price)
            throws PromoCodeExpiredException {

        if (LocalDate.now().isAfter(expirationDate)) {
            throw new PromoCodeExpiredException(
                    "Promo code " + code + " has expired");
        }

        return price * (1 - discountPercent / 100);
    }
}
