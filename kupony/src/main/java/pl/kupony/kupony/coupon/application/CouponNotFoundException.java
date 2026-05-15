package pl.kupony.kupony.coupon.application;

import org.springframework.http.HttpStatus;

public class CouponNotFoundException extends CouponException {

    public CouponNotFoundException(String code) {
        super(HttpStatus.NOT_FOUND, "COUPON_NOT_FOUND", "Coupon '%s' does not exist.".formatted(code));
    }
}
