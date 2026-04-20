package com.ldl.springboottest.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Data
public class OrderPromotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    private String promotionType;
    private Long promotionId;
    private String promotionName;
    private BigDecimal discountAmount;
    private String createTime;
}
