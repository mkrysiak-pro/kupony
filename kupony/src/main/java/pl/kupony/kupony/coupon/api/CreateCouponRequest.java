package pl.kupony.kupony.coupon.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCouponRequest(
        @NotBlank
        @Size(max = 64)
        String code,

        @Min(1)
        @Max(1_000_000)
        int maxUsages,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{2}", message = "must be an ISO 3166-1 alpha-2 country code")
        String countryCode
) {
}
