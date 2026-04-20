package com.ldl.springboottest.entity;

import lombok.Data;

import javax.persistence.*;

@Entity
@Data
public class UserCoupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userunumber;
    private Long couponId;
    private Integer status;
    private String receiveTime;
    private String useTime;
}
