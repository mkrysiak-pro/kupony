package pl.kupony.kupony.coupon.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedeemCouponRequest(
        @NotBlank
        @Size(max = 64)
        String couponCode,

        @NotBlank
        @Size(max = 128)
        String userId
) {
}
