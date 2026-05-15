package pl.kupony.kupony.coupon.domain;

import java.util.Locale;

public record CouponCode(String value) {

    public CouponCode {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be blank.");
        }
        value = value.trim();
    }

    public static CouponCode of(String value) {
        return new CouponCode(value);
    }

    public String normalized() {
        return value.toUpperCase(Locale.ROOT);
    }
}
