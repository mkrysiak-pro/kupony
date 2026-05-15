package pl.kupony.kupony.coupon.domain;

public record UserId(String value) {

    public UserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("User id must not be blank.");
        }
        value = value.trim();
    }

    public static UserId of(String value) {
        return new UserId(value);
    }
}
