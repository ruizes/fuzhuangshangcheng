package com.ldl.springboottest.entity;

import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;

@Entity
@Data
@EntityListeners(AuditingEntityListener.class)
public class ChatSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer sessionId;

    private String userUnumber;
    
    private String status;
    
    private String createTime;
    
    private String lastMessageTime;
    
    private String lastMessage;
    
    private String unreadCount;
    
    private String source;
}
