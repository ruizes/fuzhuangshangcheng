package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    List<Coupon> findBycouponType(String couponType);
    List<Coupon> findBystatus(Integer status);
    List<Coupon> findBycouponTypeAndStatus(String couponType, Integer status);
}
