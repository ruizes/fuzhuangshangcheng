package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.GlobalPromotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GlobalPromotionRepository extends JpaRepository<GlobalPromotion, Long> {
    List<GlobalPromotion> findBystatus(Integer status);
}
