package pl.kupony.kupony.coupon.application;

import org.springframework.http.HttpStatus;

public class GeoLocationUnavailableException extends CouponException {

    public GeoLocationUnavailableException(String ipAddress) {
        super(
                HttpStatus.SERVICE_UNAVAILABLE,
                "GEOLOCATION_UNAVAILABLE",
                "Country could not be resolved for IP address '%s'.".formatted(ipAddress)
        );
    }

    public GeoLocationUnavailableException(String ipAddress, Throwable cause) {
        super(
                HttpStatus.SERVICE_UNAVAILABLE,
                "GEOLOCATION_UNAVAILABLE",
                "Country could not be resolved for IP address '%s'.".formatted(ipAddress),
                cause
        );
    }
}
