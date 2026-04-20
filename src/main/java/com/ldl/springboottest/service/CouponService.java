package com.ldl.springboottest.service;

import com.ldl.springboottest.entity.*;
import com.ldl.springboottest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class CouponService {

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    @Autowired
    private OrderPromotionRepository orderPromotionRepository;

    @Autowired
    private UserRepository userRepository;

    public void distributeNewUserCoupon(String userunumber) {
        List<Coupon> newUserCoupons = couponRepository.findBycouponTypeAndStatus("NEW_USER", 1);
        if (!newUserCoupons.isEmpty()) {
            Coupon coupon = newUserCoupons.get(0);
            List<UserCoupon> existing = userCouponRepository.findByuserunumberAndCouponId(userunumber, coupon.getId());
            if (existing.isEmpty()) {
                UserCoupon userCoupon = new UserCoupon();
                userCoupon.setUserunumber(userunumber);
                userCoupon.setCouponId(coupon.getId());
                userCoupon.setStatus(0);
                userCoupon.setReceiveTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                userCouponRepository.save(userCoupon);
            }
        }
    }

    public void distributeReferralCoupon(String inviterUnumber) {
        List<Coupon> referralCoupons = couponRepository.findBycouponTypeAndStatus("REFERRAL", 1);
        if (!referralCoupons.isEmpty()) {
            Coupon coupon = referralCoupons.get(0);
            UserCoupon userCoupon = new UserCoupon();
            userCoupon.setUserunumber(inviterUnumber);
            userCoupon.setCouponId(coupon.getId());
            userCoupon.setStatus(0);
            userCoupon.setReceiveTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            userCouponRepository.save(userCoupon);
        }
    }

    public List<Map<String, Object>> getUserAvailableCoupons(String userunumber, BigDecimal totalAmount) {
        List<UserCoupon> userCoupons = userCouponRepository.findByuserunumberAndStatus(userunumber, 0);
        List<Map<String, Object>> availableCoupons = new ArrayList<>();

        for (UserCoupon userCoupon : userCoupons) {
            Optional<Coupon> couponOpt = couponRepository.findById(userCoupon.getCouponId());
            if (couponOpt.isPresent()) {
                Coupon coupon = couponOpt.get();
                if (coupon.getStatus() == 1 && totalAmount.compareTo(coupon.getMinAmount()) >= 0) {
                    Map<String, Object> couponInfo = new HashMap<>();
                    couponInfo.put("userCouponId", userCoupon.getId());
                    couponInfo.put("couponId", coupon.getId());
                    couponInfo.put("couponName", coupon.getCouponName());
                    couponInfo.put("couponType", coupon.getCouponType());
                    couponInfo.put("minAmount", coupon.getMinAmount());
                    couponInfo.put("discountAmount", coupon.getDiscountAmount());
                    couponInfo.put("description", coupon.getDescription());
                    couponInfo.put("receiveTime", userCoupon.getReceiveTime());
                    availableCoupons.add(couponInfo);
                }
            }
        }
        return availableCoupons;
    }

    public Map<String, Object> useCoupon(Long userCouponId, String orderNumber, BigDecimal totalAmount) {
        Map<String, Object> result = new HashMap<>();
        Optional<UserCoupon> userCouponOpt = userCouponRepository.findById(userCouponId);

        if (!userCouponOpt.isPresent()) {
            result.put("success", false);
            result.put("message", "优惠券不存在");
            return result;
        }

        UserCoupon userCoupon = userCouponOpt.get();
        if (userCoupon.getStatus() != 0) {
            result.put("success", false);
            result.put("message", "优惠券已被使用或已过期");
            return result;
        }

        Optional<Coupon> couponOpt = couponRepository.findById(userCoupon.getCouponId());
        if (!couponOpt.isPresent()) {
            result.put("success", false);
            result.put("message", "优惠券类型不存在");
            return result;
        }

        Coupon coupon = couponOpt.get();
        if (totalAmount.compareTo(coupon.getMinAmount()) < 0) {
            result.put("success", false);
            result.put("message", "订单金额不满足优惠券使用条件");
            return result;
        }

        userCoupon.setStatus(1);
        userCoupon.setUseTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userCouponRepository.save(userCoupon);

        OrderPromotion op = new OrderPromotion();
        op.setOrderNumber(orderNumber);
        op.setPromotionType("COUPON");
        op.setPromotionId(coupon.getId());
        op.setPromotionName(coupon.getCouponName());
        op.setDiscountAmount(coupon.getDiscountAmount());
        op.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        orderPromotionRepository.save(op);

        result.put("success", true);
        result.put("discountAmount", coupon.getDiscountAmount());
        result.put("couponName", coupon.getCouponName());
        return result;
    }

    public List<Coupon> getAllActiveCoupons() {
        return couponRepository.findBystatus(1);
    }

    public List<Map<String, Object>> getUserAllCoupons(String userunumber) {
        List<UserCoupon> userCoupons = userCouponRepository.findByuserunumber(userunumber);
        List<Map<String, Object>> result = new ArrayList<>();

        for (UserCoupon userCoupon : userCoupons) {
            Optional<Coupon> couponOpt = couponRepository.findById(userCoupon.getCouponId());
            if (couponOpt.isPresent()) {
                Coupon coupon = couponOpt.get();
                Map<String, Object> couponInfo = new HashMap<>();
                couponInfo.put("userCouponId", userCoupon.getId());
                couponInfo.put("couponId", coupon.getId());
                couponInfo.put("couponName", coupon.getCouponName());
                couponInfo.put("couponType", coupon.getCouponType());
                couponInfo.put("minAmount", coupon.getMinAmount());
                couponInfo.put("discountAmount", coupon.getDiscountAmount());
                couponInfo.put("description", coupon.getDescription());
                couponInfo.put("receiveTime", userCoupon.getReceiveTime());
                couponInfo.put("useTime", userCoupon.getUseTime());
                couponInfo.put("status", userCoupon.getStatus());
                result.add(couponInfo);
            }
        }
        return result;
    }
}
