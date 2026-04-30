package com.ldl.springboottest.controller;

import com.ldl.springboottest.entity.ChatMessage;
import com.ldl.springboottest.entity.ChatSession;
import com.ldl.springboottest.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/send")
    public Map<String, Object> sendMessage(@RequestBody Map<String, String> map) {
        Map<String, Object> result = new HashMap<>();
        
        String userUnumber = map.get("userUnumber");
        String message = map.get("message");
        
        if (userUnumber == null || userUnumber.isEmpty()) {
            userUnumber = "guest_" + System.currentTimeMillis();
        }
        
        if (message == null || message.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "消息不能为空");
            return result;
        }
        
        try {
            String response = chatService.processUserMessage(userUnumber, message.trim());
            
            result.put("success", true);
            result.put("userMessage", message.trim());
            result.put("botResponse", response);
            result.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "处理消息时出现错误：" + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    @GetMapping("/history/{userUnumber}")
    public Map<String, Object> getChatHistory(@PathVariable("userUnumber") String userUnumber) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            ChatSession session = chatService.getOrCreateSession(userUnumber);
            List<ChatMessage> messages = chatService.getSessionMessages(session.getSessionId());
            
            result.put("success", true);
            result.put("sessionId", session.getSessionId());
            result.put("messages", messages);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取聊天记录时出现错误：" + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    @PostMapping("/start/{userUnumber}")
    public Map<String, Object> startChat(@PathVariable("userUnumber") String userUnumber) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            ChatSession session = chatService.getOrCreateSession(userUnumber);
            
            result.put("success", true);
            result.put("sessionId", session.getSessionId());
            result.put("welcomeMessage", 
                "您好！我是智能客服小衣，很高兴为您服务！😊\n\n" +
                "我可以帮您：\n" +
                "1️⃣ 推荐合适的衣服\n" +
                "2️⃣ 查询订单状态\n" +
                "3️⃣ 处理售后问题\n" +
                "4️⃣ 解答常见问题\n\n" +
                "请问有什么可以帮您的吗？");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "开始会话时出现错误：" + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    @PostMapping("/end/{sessionId}")
    public Map<String, Object> endChat(@PathVariable("sessionId") Integer sessionId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            chatService.endSession(sessionId);
            result.put("success", true);
            result.put("message", "会话已结束");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "结束会话时出现错误：" + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    @GetMapping("/quickReplies")
    public Map<String, Object> getQuickReplies() {
        Map<String, Object> result = new HashMap<>();
        
        String[] quickReplies = {
            "推荐衣服",
            "查询订单",
            "售后问题",
            "物流查询",
            "尺码问题",
            "颜色款式",
            "支付问题",
            "账户问题"
        };
        
        result.put("success", true);
        result.put("quickReplies", quickReplies);
        
        return result;
    }
}
