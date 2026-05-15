package pl.kupony.kupony.coupon.application;

import org.springframework.http.HttpStatus;

public class CouponAlreadyRedeemedException extends CouponException {

    public CouponAlreadyRedeemedException(String couponCode, String userId) {
        super(
                HttpStatus.CONFLICT,
                "COUPON_ALREADY_REDEEMED",
                "User '%s' has already redeemed coupon '%s'.".formatted(userId, couponCode)
        );
    }

    public CouponAlreadyRedeemedException(String couponCode, String userId, Throwable cause) {
        super(
                HttpStatus.CONFLICT,
                "COUPON_ALREADY_REDEEMED",
                "User '%s' has already redeemed coupon '%s'.".formatted(userId, couponCode),
                cause
        );
    }
}
