package com.ldl.springboottest.controller;

import com.ldl.springboottest.entity.Coupon;
import com.ldl.springboottest.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/coupon")
public class CouponHandler {

    @Autowired
    private CouponService couponService;

    @PostMapping("/distributeNewUser/{userunumber}")
    public String distributeNewUserCoupon(@PathVariable("userunumber") String userunumber) {
        couponService.distributeNewUserCoupon(userunumber);
        return "success";
    }

    @PostMapping("/distributeReferral/{userunumber}")
    public String distributeReferralCoupon(@PathVariable("userunumber") String userunumber) {
        couponService.distributeReferralCoupon(userunumber);
        return "success";
    }

    @GetMapping("/getAvailable/{userunumber}/{totalAmount}")
    public List<Map<String, Object>> getAvailableCoupons(
            @PathVariable("userunumber") String userunumber,
            @PathVariable("totalAmount") BigDecimal totalAmount) {
        return couponService.getUserAvailableCoupons(userunumber, totalAmount);
    }

    @GetMapping("/getAll/{userunumber}")
    public List<Map<String, Object>> getAllUserCoupons(@PathVariable("userunumber") String userunumber) {
        return couponService.getUserAllCoupons(userunumber);
    }

    @GetMapping("/listActive")
    public List<Coupon> listActiveCoupons() {
        return couponService.getAllActiveCoupons();
    }

    @PostMapping("/use/{userCouponId}/{orderNumber}/{totalAmount}")
    public Map<String, Object> useCoupon(
            @PathVariable("userCouponId") Long userCouponId,
            @PathVariable("orderNumber") String orderNumber,
            @PathVariable("totalAmount") BigDecimal totalAmount) {
        return couponService.useCoupon(userCouponId, orderNumber, totalAmount);
    }
}
