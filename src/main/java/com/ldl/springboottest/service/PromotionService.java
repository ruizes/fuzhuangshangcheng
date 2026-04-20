package com.ldl.springboottest.service;

import com.ldl.springboottest.entity.*;
import com.ldl.springboottest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class PromotionService {

    @Autowired
    private BrandPromotionRepository brandPromotionRepository;

    @Autowired
    private GlobalPromotionRepository globalPromotionRepository;

    @Autowired
    private OrderPromotionRepository orderPromotionRepository;

    @Autowired
    private CartRepository cartRepository;

    public Map<String, Object> calculatePromotions(List<Cart> cartItems) {
        Map<String, Object> result = new HashMap<>();
        Map<String, List<Cart>> brandGroups = new HashMap<>();
        BigDecimal totalOriginalPrice = BigDecimal.ZERO;
        BigDecimal brandDiscountTotal = BigDecimal.ZERO;
        BigDecimal globalDiscount = BigDecimal.ZERO;
        List<Map<String, Object>> brandPromotionDetails = new ArrayList<>();

        for (Cart cart : cartItems) {
            totalOriginalPrice = totalOriginalPrice.add(new BigDecimal(cart.getCost()));
            String storename = cart.getStorename();
            if (!brandGroups.containsKey(storename)) {
                brandGroups.put(storename, new ArrayList<>());
            }
            brandGroups.get(storename).add(cart);
        }

        for (Map.Entry<String, List<Cart>> entry : brandGroups.entrySet()) {
            String storename = entry.getKey();
            List<Cart> items = entry.getValue();
            BigDecimal brandTotal = BigDecimal.ZERO;
            for (Cart item : items) {
                brandTotal = brandTotal.add(new BigDecimal(item.getCost()));
            }

            List<BrandPromotion> promotions = brandPromotionRepository.findBystorenameAndStatus(storename, 1);
            if (!promotions.isEmpty()) {
                BrandPromotion promotion = promotions.get(0);
                if (brandTotal.compareTo(promotion.getMinAmount()) >= 0) {
                    BigDecimal discount = promotion.getDiscountAmount();
                    brandDiscountTotal = brandDiscountTotal.add(discount);

                    Map<String, Object> detail = new HashMap<>();
                    detail.put("storename", storename);
                    detail.put("promotionName", promotion.getDescription());
                    detail.put("minAmount", promotion.getMinAmount());
                    detail.put("discountAmount", discount);
                    detail.put("brandTotal", brandTotal);
                    brandPromotionDetails.add(detail);
                }
            }
        }

        List<GlobalPromotion> globalPromotions = globalPromotionRepository.findBystatus(1);
        if (!globalPromotions.isEmpty() && brandDiscountTotal.compareTo(BigDecimal.ZERO) == 0) {
            GlobalPromotion globalPromotion = globalPromotions.get(0);
            if (totalOriginalPrice.compareTo(globalPromotion.getMinAmount()) >= 0) {
                globalDiscount = globalPromotion.getDiscountAmount();
            }
        }

        result.put("totalOriginalPrice", totalOriginalPrice);
        result.put("brandDiscountTotal", brandDiscountTotal);
        result.put("globalDiscount", globalDiscount);
        result.put("brandPromotionDetails", brandPromotionDetails);
        result.put("finalPrice", totalOriginalPrice.subtract(brandDiscountTotal).subtract(globalDiscount));

        return result;
    }

    public void saveOrderPromotions(String orderNumber, Map<String, Object> promotionResult) {
        BigDecimal brandDiscountTotal = (BigDecimal) promotionResult.get("brandDiscountTotal");
        BigDecimal globalDiscount = (BigDecimal) promotionResult.get("globalDiscount");
        List<Map<String, Object>> brandPromotionDetails = (List<Map<String, Object>>) promotionResult.get("brandPromotionDetails");

        if (brandDiscountTotal.compareTo(BigDecimal.ZERO) > 0) {
            for (Map<String, Object> detail : brandPromotionDetails) {
                OrderPromotion op = new OrderPromotion();
                op.setOrderNumber(orderNumber);
                op.setPromotionType("BRAND");
                op.setPromotionName((String) detail.get("promotionName"));
                op.setDiscountAmount((BigDecimal) detail.get("discountAmount"));
                op.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                orderPromotionRepository.save(op);
            }
        }

        if (globalDiscount.compareTo(BigDecimal.ZERO) > 0) {
            OrderPromotion op = new OrderPromotion();
            op.setOrderNumber(orderNumber);
            op.setPromotionType("GLOBAL");
            op.setPromotionName("全场满600减50");
            op.setDiscountAmount(globalDiscount);
            op.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            orderPromotionRepository.save(op);
        }
    }
}
