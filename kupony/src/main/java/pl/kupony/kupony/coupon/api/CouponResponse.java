package pl.kupony.kupony.coupon.api;

import pl.kupony.kupony.coupon.domain.Coupon;

import java.time.Instant;
import java.util.UUID;

public record CouponResponse(
        UUID id,
        String code,
        Instant createdAt,
        int maxUsages,
        int currentUsages,
        String countryCode
) {

    public static CouponResponse from(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getCreatedAt(),
                coupon.getMaxUsages(),
                coupon.getCurrentUsages(),
                coupon.getCountryCode()
        );
    }
}
