package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.KnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Integer> {
    
    List<KnowledgeBase> findBystatusOrderByPriorityDesc(String status);
    
    List<KnowledgeBase> findBycategoryAndStatusOrderByPriorityDesc(String category, String status);
}
