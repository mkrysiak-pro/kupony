package pl.kupony.kupony.coupon.application;

import org.springframework.http.HttpStatus;

public class CouponCountryMismatchException extends CouponException {

    public CouponCountryMismatchException(String couponCode, String expectedCountryCode, String actualCountryCode) {
        super(
                HttpStatus.FORBIDDEN,
                "COUPON_COUNTRY_MISMATCH",
                "Coupon '%s' can be redeemed only from '%s', but request country was '%s'."
                        .formatted(couponCode, expectedCountryCode, actualCountryCode)
        );
    }
}
