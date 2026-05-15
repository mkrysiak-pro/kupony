package pl.kupony.kupony.coupon.application;

public record CreateCouponCommand(
        String code,
        int maxUsages,
        String countryCode
) {
}
