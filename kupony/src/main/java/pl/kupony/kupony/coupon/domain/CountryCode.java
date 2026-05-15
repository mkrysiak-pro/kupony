package pl.kupony.kupony.coupon.domain;

import java.util.Locale;

public record CountryCode(String value) {

    public CountryCode {
        if (value == null || !value.trim().matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException("Country code must be an ISO 3166-1 alpha-2 code.");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
    }

    public static CountryCode of(String value) {
        return new CountryCode(value);
    }
}
