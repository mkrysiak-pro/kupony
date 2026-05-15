package pl.kupony.kupony.coupon.api;

import pl.kupony.kupony.coupon.application.CouponRedemptionResult;

import java.time.Instant;
import java.util.UUID;

public record CouponRedemptionResponse(
        UUID redemptionId,
        String couponCode,
        String userId,
        Instant redeemedAt,
        String countryCode,
        int currentUsages,
        int maxUsages,
        String status
) {

    static CouponRedemptionResponse from(CouponRedemptionResult result) {
        return new CouponRedemptionResponse(
                result.redemptionId(),
                result.couponCode(),
                result.userId(),
                result.redeemedAt(),
                result.countryCode(),
                result.currentUsages(),
                result.maxUsages(),
                "REDEEMED"
        );
    }
}
