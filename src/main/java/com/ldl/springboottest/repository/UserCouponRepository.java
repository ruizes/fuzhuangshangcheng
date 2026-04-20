package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.UserCoupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {
    List<UserCoupon> findByuserunumber(String userunumber);
    List<UserCoupon> findByuserunumberAndStatus(String userunumber, Integer status);
    List<UserCoupon> findByuserunumberAndCouponId(String userunumber, Long couponId);
}
