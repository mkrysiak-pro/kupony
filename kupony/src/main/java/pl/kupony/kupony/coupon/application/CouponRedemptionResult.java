package pl.kupony.kupony.coupon.application;

import pl.kupony.kupony.coupon.domain.Coupon;
import pl.kupony.kupony.coupon.domain.CouponRedemption;

import java.time.Instant;
import java.util.UUID;

public record CouponRedemptionResult(
        UUID redemptionId,
        String couponCode,
        String userId,
        Instant redeemedAt,
        String countryCode,
        int currentUsages,
        int maxUsages
) {

    static CouponRedemptionResult from(CouponRedemption redemption, Coupon coupon) {
        return new CouponRedemptionResult(
                redemption.getId(),
                coupon.getCode(),
                redemption.getUserId(),
                redemption.getRedeemedAt(),
                redemption.getCountryCode(),
                coupon.getCurrentUsages(),
                coupon.getMaxUsages()
        );
    }
}
