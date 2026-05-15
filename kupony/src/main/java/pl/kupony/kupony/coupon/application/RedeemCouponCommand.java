package pl.kupony.kupony.coupon.application;

public record RedeemCouponCommand(
        String couponCode,
        String userId,
        String ipAddress
) {
}
