package pl.kupony.kupony.coupon.application;

import org.springframework.http.HttpStatus;

public class CouponUsageLimitReachedException extends CouponException {

    public CouponUsageLimitReachedException(String couponCode) {
        super(
                HttpStatus.CONFLICT,
                "COUPON_USAGE_LIMIT_REACHED",
                "Coupon '%s' has reached its usage limit.".formatted(couponCode)
        );
    }
}
