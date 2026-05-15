package pl.kupony.kupony.coupon.application;

import org.springframework.http.HttpStatus;

public class DuplicateCouponException extends CouponException {

    public DuplicateCouponException(String code) {
        super(HttpStatus.CONFLICT, "COUPON_ALREADY_EXISTS", "Coupon with code '%s' already exists.".formatted(code));
    }

    public DuplicateCouponException(String code, Throwable cause) {
        super(HttpStatus.CONFLICT, "COUPON_ALREADY_EXISTS", "Coupon with code '%s' already exists.".formatted(code), cause);
    }
}
