package com.ldl.springboottest.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@EntityListeners(AuditingEntityListener.class)
public class AfterSale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer afterSaleId;

    private Integer orderDetailId;
    private String orderOnumber;
    private String userUnumber;
    private String storeName;

    private String afterSaleType;
    private String afterSaleStatus;

    private String applyReason;
    private String applyAmount;
    private String applyTime;

    private String auditTime;
    private String rejectReason;

    private String returnLogisticsNo;
    private String returnTime;

    private String receiveTime;

    private String refundTime;

    private String appealReason;
    private String appealStatus;
    private String appealResult;
    private String appealHandleTime;
    private String appealHandler;

    private String commodityName;
    private String commodityPrice;
    private String commodityCount;
    private String commodityColor;
    private String commoditySize;
}
