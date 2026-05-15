package pl.kupony.kupony.coupon.infrastructure.geolocation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.kupony.kupony.coupon.application.GeoLocationUnavailableException;
import pl.kupony.kupony.coupon.domain.CountryCode;
import pl.kupony.kupony.coupon.domain.IpAddress;
import pl.kupony.kupony.shared.resilience.CircuitBreakerOpenException;
import pl.kupony.kupony.shared.resilience.SimpleCircuitBreaker;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Service
public class IpApiGeoLocationService implements GeoLocationService {

    private static final String SUCCESS_STATUS = "success";

    private final RestClient restClient;
    private final SimpleCircuitBreaker circuitBreaker;
    private final boolean enabled;
    private final CountryCode localCountryCode;

    public IpApiGeoLocationService(
            RestClient.Builder restClientBuilder,
            SimpleCircuitBreaker circuitBreaker,
            @Value("${kupony.geolocation.base-url}") String baseUrl,
            @Value("${kupony.geolocation.enabled:true}") boolean enabled,
            @Value("${kupony.geolocation.local-country-code:PL}") String localCountryCode
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.circuitBreaker = circuitBreaker;
        this.enabled = enabled;
        this.localCountryCode = CountryCode.of(localCountryCode);
    }

    @Override
    public CountryCode resolveCountryCode(IpAddress ipAddress) {
        if (!enabled || isLocalAddress(ipAddress)) {
            return localCountryCode;
        }

        try {
            return circuitBreaker.execute(() -> resolveRemoteCountryCode(ipAddress));
        } catch (CircuitBreakerOpenException exception) {
            throw new GeoLocationUnavailableException(ipAddress.value(), exception);
        }
    }

    private CountryCode resolveRemoteCountryCode(IpAddress ipAddress) {
        try {
            IpApiResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/{ipAddress}")
                            .queryParam("fields", "status,countryCode,message")
                            .build(ipAddress.value()))
                    .retrieve()
                    .body(IpApiResponse.class);

            if (response == null || !SUCCESS_STATUS.equalsIgnoreCase(response.status()) || response.countryCode() == null) {
                throw new GeoLocationUnavailableException(ipAddress.value());
            }

            return CountryCode.of(response.countryCode());
        } catch (RestClientException exception) {
            throw new GeoLocationUnavailableException(ipAddress.value(), exception);
        }
    }

    private boolean isLocalAddress(IpAddress ipAddress) {
        try {
            InetAddress address = InetAddress.getByName(ipAddress.value());
            return address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isSiteLocalAddress();
        } catch (UnknownHostException exception) {
            throw new GeoLocationUnavailableException(ipAddress.value(), exception);
        }
    }

    private record IpApiResponse(String status, String countryCode, String message) {
    }
}
