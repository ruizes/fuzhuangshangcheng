package com.ldl.springboottest.controller;

import com.ldl.springboottest.entity.Cart;
import com.ldl.springboottest.repository.CartRepository;
import com.ldl.springboottest.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/promotion")
public class PromotionHandler {

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private CartRepository cartRepository;

    @PostMapping("/calculate")
    public Map<String, Object> calculatePromotions(@RequestBody Integer[] cartids) {
        List<Cart> carts = new ArrayList<>();
        for (Integer cartid : cartids) {
            carts.add(cartRepository.findById(cartid).get());
        }
        return promotionService.calculatePromotions(carts);
    }

    @PostMapping("/calculateByCartItems")
    public Map<String, Object> calculatePromotionsByCartItems(@RequestBody List<Cart> cartItems) {
        return promotionService.calculatePromotions(cartItems);
    }
}
