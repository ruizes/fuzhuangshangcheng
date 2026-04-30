package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Integer> {
    
    List<ChatSession> findByuserUnumberOrderByLastMessageTimeDesc(String userUnumber);
    
    Optional<ChatSession> findByuserUnumberAndStatus(String userUnumber, String status);
}
