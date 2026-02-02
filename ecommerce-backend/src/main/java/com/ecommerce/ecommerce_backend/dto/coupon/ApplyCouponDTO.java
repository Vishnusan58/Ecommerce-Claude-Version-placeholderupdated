package com.ecommerce.ecommerce_backend.dto.coupon;

public class ApplyCouponDTO {

    private String couponCode;
    private double orderAmount;

    public ApplyCouponDTO() {}

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public double getOrderAmount() { return orderAmount; }
    public void setOrderAmount(double orderAmount) { this.orderAmount = orderAmount; }
}
