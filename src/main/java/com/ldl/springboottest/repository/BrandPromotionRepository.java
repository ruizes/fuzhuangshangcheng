package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.BrandPromotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BrandPromotionRepository extends JpaRepository<BrandPromotion, Long> {
    List<BrandPromotion> findBystorename(String storename);
    List<BrandPromotion> findBystorenameAndStatus(String storename, Integer status);
}
