package com.wuyingleyue.service;

import com.wuyingleyue.entity.ChatRecord;
import java.util.List;
import java.util.Map;

public interface ChatService {
    
    Map<String, Object> chat(Long userId, Long avatarId, String message);
    
    void saveUserMessage(Long userId, Long avatarId, String message, String response);
    
    void saveAssistantMessage(Long userId, Long avatarId, String message);
    
    void summarizeConversation(Long userId, Long avatarId);
    
    List<ChatRecord> getHistory(Long userId, Long avatarId);
    
    void deleteMessage(Long messageId, Long userId);
}
