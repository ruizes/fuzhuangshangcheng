package com.ldl.springboottest.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Data
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String couponName;
    private String couponType;
    private BigDecimal minAmount;
    private BigDecimal discountAmount;
    private String description;
    private Integer totalCount;
    private Integer usedCount;
    private Integer status;
    private String startTime;
    private String endTime;
}
