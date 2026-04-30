package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {
    
    List<ChatMessage> findBysessionIdOrderByCreateTimeAsc(Integer sessionId);
    
    List<ChatMessage> findBysessionIdOrderByCreateTimeDesc(Integer sessionId);
}
