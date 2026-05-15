package pl.kupony.kupony.coupon.application;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kupony.kupony.coupon.domain.Coupon;
import pl.kupony.kupony.coupon.domain.CouponCode;
import pl.kupony.kupony.coupon.domain.CouponRedemption;
import pl.kupony.kupony.coupon.domain.CouponRedemptionRepository;
import pl.kupony.kupony.coupon.domain.CouponRepository;
import pl.kupony.kupony.coupon.domain.CountryCode;
import pl.kupony.kupony.coupon.domain.IpAddress;
import pl.kupony.kupony.coupon.domain.UserId;
import pl.kupony.kupony.coupon.infrastructure.geolocation.GeoLocationService;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository redemptionRepository;
    private final GeoLocationService geoLocationService;
    private final Clock clock;

    @Transactional
    public Coupon createCoupon(CreateCouponCommand command) {
        CouponCode couponCode = CouponCode.of(command.code());
        CountryCode countryCode = CountryCode.of(command.countryCode());

        if (couponRepository.existsByCode(couponCode)) {
            throw new DuplicateCouponException(command.code());
        }

        Coupon coupon = Coupon.create(
                couponCode,
                Instant.now(clock),
                command.maxUsages(),
                countryCode
        );

        try {
            return couponRepository.saveAndFlush(coupon);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateCouponException(command.code(), exception);
        }
    }

    @Transactional
    public CouponRedemptionResult redeemCoupon(RedeemCouponCommand command) {
        CouponCode couponCode = CouponCode.of(command.couponCode());
        UserId userId = UserId.of(command.userId());
        IpAddress ipAddress = IpAddress.of(command.ipAddress());

        Coupon coupon = couponRepository.findByCode(couponCode)
                .orElseThrow(() -> new CouponNotFoundException(command.couponCode()));

        if (redemptionRepository.existsByCouponIdAndUserId(coupon.getId(), userId.value())) {
            throw new CouponAlreadyRedeemedException(command.couponCode(), command.userId());
        }

        CountryCode userCountryCode = geoLocationService.resolveCountryCode(ipAddress);
        if (!coupon.isForCountry(userCountryCode)) {
            throw new CouponCountryMismatchException(coupon.getCode(), coupon.getCountryCode(), userCountryCode.value());
        }

        int updatedRows = couponRepository.incrementUsageIfAvailable(coupon.getId());
        if (updatedRows == 0) {
            throw new CouponUsageLimitReachedException(coupon.getCode());
        }

        Coupon refreshedCoupon = couponRepository.findById(coupon.getId())
                .orElseThrow(() -> new CouponNotFoundException(command.couponCode()));
        CouponRedemption redemption = new CouponRedemption(
                refreshedCoupon,
                userId,
                Instant.now(clock),
                ipAddress,
                userCountryCode
        );

        try {
            CouponRedemption saved = redemptionRepository.saveAndFlush(redemption);
            return CouponRedemptionResult.from(saved, refreshedCoupon);
        } catch (DataIntegrityViolationException exception) {
            throw new CouponAlreadyRedeemedException(command.couponCode(), command.userId(), exception);
        }
    }

    @Transactional(readOnly = true)
    public Coupon getCoupon(UUID id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException(id.toString()));
    }
}
