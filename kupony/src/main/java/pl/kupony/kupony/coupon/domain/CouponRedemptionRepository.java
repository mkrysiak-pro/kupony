package pl.kupony.kupony.coupon.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, UUID> {

    boolean existsByCouponIdAndUserId(UUID couponId, String userId);

    long countByCouponId(UUID couponId);
}
