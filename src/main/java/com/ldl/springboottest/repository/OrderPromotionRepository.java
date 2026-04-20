package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.OrderPromotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderPromotionRepository extends JpaRepository<OrderPromotion, Long> {
    List<OrderPromotion> findByorderNumber(String orderNumber);
}
