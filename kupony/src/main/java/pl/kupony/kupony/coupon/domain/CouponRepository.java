package pl.kupony.kupony.coupon.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    Optional<Coupon> findByCodeNormalized(String codeNormalized);

    boolean existsByCodeNormalized(String codeNormalized);

    default Optional<Coupon> findByCode(CouponCode couponCode) {
        return findByCodeNormalized(couponCode.normalized());
    }

    default boolean existsByCode(CouponCode couponCode) {
        return existsByCodeNormalized(couponCode.normalized());
    }

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Coupon c
            set c.currentUsages = c.currentUsages + 1
            where c.id = :couponId
              and c.currentUsages < c.maxUsages
            """)
    int incrementUsageIfAvailable(@Param("couponId") UUID couponId);
}
