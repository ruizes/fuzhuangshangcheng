package com.ldl.springboottest.entity;

import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;

@Entity
@Data
@EntityListeners(AuditingEntityListener.class)
public class KnowledgeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer kbId;

    private String category;
    
    private String question;
    
    private String keywords;
    
    private String answer;
    
    private String relatedType;
    
    private Integer priority;
    
    private String status;
    
    private String createTime;
    
    private String updateTime;
}
