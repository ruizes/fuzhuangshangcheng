package com.ldl.springboottest.config;

import com.ldl.springboottest.entity.*;
import com.ldl.springboottest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private BrandPromotionRepository brandPromotionRepository;

    @Autowired
    private GlobalPromotionRepository globalPromotionRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    @Override
    public void run(String... args) throws Exception {
        initBrandPromotions();
        initGlobalPromotions();
        initCoupons();
        initUserCoupons();
    }

    private void initBrandPromotions() {
        List<BrandPromotion> existing = brandPromotionRepository.findAll();
        if (!existing.isEmpty()) {
            return;
        }

        BrandPromotion p1 = new BrandPromotion();
        p1.setStorename("怡情姿旗舰店");
        p1.setMinAmount(new BigDecimal("500.00"));
        p1.setDiscountAmount(new BigDecimal("50.00"));
        p1.setDescription("怡情姿旗舰店满500减50");
        p1.setStatus(1);
        p1.setStartTime("2024-01-01 00:00:00");
        p1.setEndTime("2025-12-31 23:59:59");
        brandPromotionRepository.save(p1);

        BrandPromotion p2 = new BrandPromotion();
        p2.setStorename("侃侃衣诚旗舰店");
        p2.setMinAmount(new BigDecimal("300.00"));
        p2.setDiscountAmount(new BigDecimal("30.00"));
        p2.setDescription("侃侃衣诚旗舰店满300减30");
        p2.setStatus(1);
        p2.setStartTime("2024-01-01 00:00:00");
        p2.setEndTime("2025-12-31 23:59:59");
        brandPromotionRepository.save(p2);

        BrandPromotion p3 = new BrandPromotion();
        p3.setStorename("锐雪加");
        p3.setMinAmount(new BigDecimal("400.00"));
        p3.setDiscountAmount(new BigDecimal("40.00"));
        p3.setDescription("锐雪加满400减40");
        p3.setStatus(1);
        p3.setStartTime("2024-01-01 00:00:00");
        p3.setEndTime("2025-12-31 23:59:59");
        brandPromotionRepository.save(p3);

        BrandPromotion p4 = new BrandPromotion();
        p4.setStorename("PRICH官方旗舰店");
        p4.setMinAmount(new BigDecimal("800.00"));
        p4.setDiscountAmount(new BigDecimal("100.00"));
        p4.setDescription("PRICH官方旗舰店满800减100");
        p4.setStatus(1);
        p4.setStartTime("2024-01-01 00:00:00");
        p4.setEndTime("2025-12-31 23:59:59");
        brandPromotionRepository.save(p4);

        BrandPromotion p5 = new BrandPromotion();
        p5.setStorename("深圳铭薇服饰");
        p5.setMinAmount(new BigDecimal("200.00"));
        p5.setDiscountAmount(new BigDecimal("20.00"));
        p5.setDescription("深圳铭薇服饰满200减20");
        p5.setStatus(1);
        p5.setStartTime("2024-01-01 00:00:00");
        p5.setEndTime("2025-12-31 23:59:59");
        brandPromotionRepository.save(p5);

        BrandPromotion p6 = new BrandPromotion();
        p6.setStorename("衣家伊人");
        p6.setMinAmount(new BigDecimal("250.00"));
        p6.setDiscountAmount(new BigDecimal("25.00"));
        p6.setDescription("衣家伊人满250减25");
        p6.setStatus(1);
        p6.setStartTime("2024-01-01 00:00:00");
        p6.setEndTime("2025-12-31 23:59:59");
        brandPromotionRepository.save(p6);
    }

    private void initGlobalPromotions() {
        List<GlobalPromotion> existing = globalPromotionRepository.findAll();
        if (!existing.isEmpty()) {
            return;
        }

        GlobalPromotion p = new GlobalPromotion();
        p.setPromotionName("全场满600减50");
        p.setMinAmount(new BigDecimal("600.00"));
        p.setDiscountAmount(new BigDecimal("50.00"));
        p.setDescription("不同品牌商品统一满600减50，与品牌满减不重叠");
        p.setStatus(1);
        p.setStartTime("2024-01-01 00:00:00");
        p.setEndTime("2025-12-31 23:59:59");
        globalPromotionRepository.save(p);
    }

    private void initCoupons() {
        List<Coupon> existing = couponRepository.findAll();
        if (!existing.isEmpty()) {
            return;
        }

        Coupon c1 = new Coupon();
        c1.setCouponName("新人专享券");
        c1.setCouponType("NEW_USER");
        c1.setMinAmount(new BigDecimal("100.00"));
        c1.setDiscountAmount(new BigDecimal("20.00"));
        c1.setDescription("新用户注册专享，满100减20");
        c1.setTotalCount(10000);
        c1.setUsedCount(0);
        c1.setStatus(1);
        c1.setStartTime("2024-01-01 00:00:00");
        c1.setEndTime("2025-12-31 23:59:59");
        couponRepository.save(c1);

        Coupon c2 = new Coupon();
        c2.setCouponName("邀请好友券");
        c2.setCouponType("REFERRAL");
        c2.setMinAmount(new BigDecimal("200.00"));
        c2.setDiscountAmount(new BigDecimal("30.00"));
        c2.setDescription("邀请好友注册成功获得，满200减30");
        c2.setTotalCount(10000);
        c2.setUsedCount(0);
        c2.setStatus(1);
        c2.setStartTime("2024-01-01 00:00:00");
        c2.setEndTime("2025-12-31 23:59:59");
        couponRepository.save(c2);

        Coupon c3 = new Coupon();
        c3.setCouponName("会员专享券");
        c3.setCouponType("NORMAL");
        c3.setMinAmount(new BigDecimal("500.00"));
        c3.setDiscountAmount(new BigDecimal("50.00"));
        c3.setDescription("会员专享优惠券，满500减50");
        c3.setTotalCount(5000);
        c3.setUsedCount(0);
        c3.setStatus(1);
        c3.setStartTime("2024-01-01 00:00:00");
        c3.setEndTime("2025-12-31 23:59:59");
        couponRepository.save(c3);

        Coupon c4 = new Coupon();
        c4.setCouponName("限时特惠券");
        c4.setCouponType("NORMAL");
        c4.setMinAmount(new BigDecimal("300.00"));
        c4.setDiscountAmount(new BigDecimal("40.00"));
        c4.setDescription("限时特惠，满300减40");
        c4.setTotalCount(2000);
        c4.setUsedCount(0);
        c4.setStatus(1);
        c4.setStartTime("2024-01-01 00:00:00");
        c4.setEndTime("2025-06-30 23:59:59");
        couponRepository.save(c4);
    }

    private void initUserCoupons() {
        List<UserCoupon> existing = userCouponRepository.findAll();
        if (!existing.isEmpty()) {
            return;
        }

        UserCoupon uc1 = new UserCoupon();
        uc1.setUserunumber("170705107");
        uc1.setCouponId(1L);
        uc1.setStatus(0);
        uc1.setReceiveTime("2024-01-01 10:00:00");
        uc1.setUseTime(null);
        userCouponRepository.save(uc1);

        UserCoupon uc2 = new UserCoupon();
        uc2.setUserunumber("170705107");
        uc2.setCouponId(3L);
        uc2.setStatus(0);
        uc2.setReceiveTime("2024-01-01 10:00:00");
        uc2.setUseTime(null);
        userCouponRepository.save(uc2);

        UserCoupon uc3 = new UserCoupon();
        uc3.setUserunumber("170705106");
        uc3.setCouponId(1L);
        uc3.setStatus(0);
        uc3.setReceiveTime("2024-01-01 10:00:00");
        uc3.setUseTime(null);
        userCouponRepository.save(uc3);

        UserCoupon uc4 = new UserCoupon();
        uc4.setUserunumber("170705101");
        uc4.setCouponId(1L);
        uc4.setStatus(0);
        uc4.setReceiveTime("2024-01-01 10:00:00");
        uc4.setUseTime(null);
        userCouponRepository.save(uc4);

        UserCoupon uc5 = new UserCoupon();
        uc5.setUserunumber("170705104");
        uc5.setCouponId(2L);
        uc5.setStatus(0);
        uc5.setReceiveTime("2024-01-01 10:00:00");
        uc5.setUseTime(null);
        userCouponRepository.save(uc5);
    }
}
