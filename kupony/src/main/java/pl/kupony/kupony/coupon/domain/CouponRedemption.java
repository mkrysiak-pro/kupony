package pl.kupony.kupony.coupon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
        name = "coupon_redemptions",
        uniqueConstraints = @UniqueConstraint(name = "uk_coupon_redemptions_coupon_user", columnNames = {"coupon_id", "user_id"})
)
public class CouponRedemption {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon;

    @Column(name = "user_id", nullable = false, length = 128)
    private String userId;

    @Column(name = "redeemed_at", nullable = false)
    private Instant redeemedAt;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    public CouponRedemption(Coupon coupon, String userId, Instant redeemedAt, String ipAddress, String countryCode) {
        this(coupon, UserId.of(userId), redeemedAt, IpAddress.of(ipAddress), CountryCode.of(countryCode));
    }

    public CouponRedemption(Coupon coupon, UserId userId, Instant redeemedAt, IpAddress ipAddress, CountryCode countryCode) {
        this.id = UUID.randomUUID();
        this.coupon = coupon;
        this.userId = userId.value();
        this.redeemedAt = redeemedAt;
        this.ipAddress = ipAddress.value();
        this.countryCode = countryCode.value();
    }
}
