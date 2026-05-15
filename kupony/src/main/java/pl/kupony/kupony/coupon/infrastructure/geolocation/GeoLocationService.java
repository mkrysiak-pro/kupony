package pl.kupony.kupony.coupon.infrastructure.geolocation;

import pl.kupony.kupony.coupon.domain.CountryCode;
import pl.kupony.kupony.coupon.domain.IpAddress;

public interface GeoLocationService {

    CountryCode resolveCountryCode(IpAddress ipAddress);
}
