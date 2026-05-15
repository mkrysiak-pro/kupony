package pl.kupony.kupony.coupon.application;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class CouponException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    protected CouponException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    protected CouponException(HttpStatus status, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }

}
