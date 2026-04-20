package com.ldl.springboottest.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Data
public class GlobalPromotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String promotionName;
    private BigDecimal minAmount;
    private BigDecimal discountAmount;
    private String description;
    private Integer status;
    private String startTime;
    private String endTime;
}
