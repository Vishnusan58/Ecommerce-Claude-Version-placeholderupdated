package com.ecommerce.ecommerce_backend.service.user;

import com.ecommerce.ecommerce_backend.dto.coupon.CouponListDTO;
import com.ecommerce.ecommerce_backend.dto.coupon.CouponResponseDTO;
import com.ecommerce.ecommerce_backend.model.Coupon;
import com.ecommerce.ecommerce_backend.repository.CouponRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    /**
     * Get all active and valid coupons
     */
    public List<CouponListDTO> getAvailableCoupons() {
        List<Coupon> coupons = couponRepository.findAllActiveCoupons(LocalDateTime.now());
        return coupons.stream()
                .map(this::mapToListDTO)
                .collect(Collectors.toList());
    }

    private CouponListDTO mapToListDTO(Coupon coupon) {
        CouponListDTO dto = new CouponListDTO();
        dto.setId(coupon.getId());
        dto.setCode(coupon.getCode());
        dto.setDiscountType(coupon.getDiscountType());
        dto.setDiscountValue(coupon.getDiscountValue());
        dto.setMinOrderValue(coupon.getMinOrderValue());
        dto.setMaxDiscount(coupon.getMaxDiscount());
        dto.setValidUntil(coupon.getValidUntil());
        return dto;
    }

    /**
     * Apply coupon by code and calculate discount for given order amount
     */
    public CouponResponseDTO applyCoupon(String couponCode, double orderAmount) {
        CouponResponseDTO response = new CouponResponseDTO();

        Coupon coupon = couponRepository.findByCode(couponCode)
                .orElse(null);

        if (coupon == null) {
            response.setApplied(false);
            response.setCode(couponCode);
            response.setDiscountAmount(0);
            return response;
        }

        // Validate coupon
        LocalDateTime now = LocalDateTime.now();
        if (!coupon.isActive()) {
            response.setApplied(false);
            response.setCode(couponCode);
            response.setDiscountAmount(0);
            return response;
        }

        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            response.setApplied(false);
            response.setCode(couponCode);
            response.setDiscountAmount(0);
            return response;
        }

        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil())) {
            response.setApplied(false);
            response.setCode(couponCode);
            response.setDiscountAmount(0);
            return response;
        }

        if (coupon.getUsageLimit() > 0 && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            response.setApplied(false);
            response.setCode(couponCode);
            response.setDiscountAmount(0);
            return response;
        }

        if (orderAmount < coupon.getMinOrderValue()) {
            response.setApplied(false);
            response.setCode(couponCode);
            response.setDiscountAmount(0);
            return response;
        }

        // Calculate discount
        double discount = calculateDiscount(coupon, orderAmount);

        response.setApplied(true);
        response.setCode(coupon.getCode());
        response.setDiscountAmount(discount);

        return response;
    }

    /**
     * Apply coupon by code (backward compatible - no order amount)
     */
    public CouponResponseDTO applyCoupon(String couponCode) {
        return applyCoupon(couponCode, Double.MAX_VALUE);
    }

    /**
     * Calculate discount based on coupon type
     */
    public double calculateDiscount(Coupon coupon, double orderAmount) {
        double discount;

        if ("PERCENTAGE".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = orderAmount * (coupon.getDiscountValue() / 100);
            // Apply max discount cap if set
            if (coupon.getMaxDiscount() != null && discount > coupon.getMaxDiscount()) {
                discount = coupon.getMaxDiscount();
            }
        } else {
            // FIXED discount
            discount = coupon.getDiscountValue();
        }

        // Ensure discount doesn't exceed order amount
        return Math.min(discount, orderAmount);
    }
}
