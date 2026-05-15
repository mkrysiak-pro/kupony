package pl.kupony.kupony.coupon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "coupons",
        uniqueConstraints = @UniqueConstraint(name = "uk_coupons_code_normalized", columnNames = "code_normalized")
)
public class Coupon {

    @Id
    private UUID id;

    @Column(nullable = false, length = 64)
    private String code;

    @Column(name = "code_normalized", nullable = false, length = 64)
    private String codeNormalized;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "max_usages", nullable = false)
    private int maxUsages;

    @Column(name = "current_usages", nullable = false)
    private int currentUsages;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    private Coupon(UUID id, CouponCode couponCode, Instant createdAt, int maxUsages, CountryCode countryCode) {
        this.id = id;
        this.code = couponCode.value();
        this.codeNormalized = couponCode.normalized();
        this.createdAt = createdAt;
        this.maxUsages = maxUsages;
        this.currentUsages = 0;
        this.countryCode = countryCode.value();
    }

    public static Coupon create(String code, Instant createdAt, int maxUsages, String countryCode) {
        return create(CouponCode.of(code), createdAt, maxUsages, CountryCode.of(countryCode));
    }

    public static Coupon create(CouponCode couponCode, Instant createdAt, int maxUsages, CountryCode countryCode) {
        return new Coupon(UUID.randomUUID(), couponCode, createdAt, maxUsages, countryCode);
    }

    public boolean isAvailable() {
        return currentUsages < maxUsages;
    }

    public boolean isForCountry(CountryCode candidateCountryCode) {
        return countryCode.equals(candidateCountryCode.value());
    }

    public static String normalizeCode(String code) {
        return CouponCode.of(code).normalized();
    }
}
