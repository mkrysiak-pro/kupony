package pl.kupony.kupony.coupon.domain;

public record IpAddress(String value) {

    public IpAddress {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("IP address must not be blank.");
        }
        value = value.trim();
    }

    public static IpAddress of(String value) {
        return new IpAddress(value);
    }
}
