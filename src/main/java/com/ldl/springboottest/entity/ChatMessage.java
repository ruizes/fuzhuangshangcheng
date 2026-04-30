package com.ldl.springboottest.entity;

import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;

@Entity
@Data
@EntityListeners(AuditingEntityListener.class)
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer messageId;

    private Integer sessionId;
    
    private String sender;
    
    private String senderType;
    
    private String content;
    
    private String messageType;
    
    private String createTime;
    
    private String recommendedCommodities;
    
    private String relatedOrderNumber;
    
    private String relatedType;
    
    private String relatedId;
}
