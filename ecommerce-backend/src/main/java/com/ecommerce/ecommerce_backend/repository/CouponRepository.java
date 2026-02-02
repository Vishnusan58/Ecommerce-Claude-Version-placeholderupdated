package com.ecommerce.ecommerce_backend.repository;

import com.ecommerce.ecommerce_backend.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Optional<Coupon> findByCode(String code);

    @Query("SELECT c FROM Coupon c WHERE c.active = true AND c.validFrom <= :now AND c.validUntil >= :now AND c.usedCount < c.usageLimit")
    List<Coupon> findAllActiveCoupons(LocalDateTime now);
}
