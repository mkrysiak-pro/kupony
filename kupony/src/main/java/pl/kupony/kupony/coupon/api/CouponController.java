package pl.kupony.kupony.coupon.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.kupony.kupony.coupon.application.CouponRedemptionResult;
import pl.kupony.kupony.coupon.application.CouponService;
import pl.kupony.kupony.coupon.application.CreateCouponCommand;
import pl.kupony.kupony.coupon.application.RedeemCouponCommand;
import pl.kupony.kupony.coupon.domain.Coupon;

import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final ClientIpResolver clientIpResolver;

    @PostMapping("/coupons")
    public ResponseEntity<CouponResponse> createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        Coupon coupon = couponService.createCoupon(new CreateCouponCommand(
                request.code(),
                request.maxUsages(),
                request.countryCode()
        ));

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(coupon.getId())
                .toUri();

        return ResponseEntity.created(location).body(CouponResponse.from(coupon));
    }

    @PostMapping("/coupon-redemptions")
    public ResponseEntity<CouponRedemptionResponse> redeemCoupon(
            @Valid @RequestBody RedeemCouponRequest request,
            HttpServletRequest httpRequest
    ) {
        String ipAddress = clientIpResolver.resolve(httpRequest);
        CouponRedemptionResult result = couponService.redeemCoupon(new RedeemCouponCommand(
                request.couponCode(),
                request.userId(),
                ipAddress
        ));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CouponRedemptionResponse.from(result));
    }
}
