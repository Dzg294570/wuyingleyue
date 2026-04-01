package com.wuyingleyue.controller;

import com.wuyingleyue.entity.ChatRecord;
import com.wuyingleyue.service.ChatService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> chat(
            @RequestBody ChatRequest request) {

        log.info("收到聊天请求 - userId:{}, avatarId:{}, message:{}",
                request.getUserId(), request.getAvatarId(), request.getMessage());

        Map<String, Object> result = chatService.chat(
            request.getUserId(),
            request.getAvatarId(),
            request.getMessage()
        );

        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ChatRecord>> getHistory(
            @RequestParam Long userId,
            @RequestParam Long avatarId) {

        log.info("查询历史对话 - userId:{}, avatarId:{}", userId, avatarId);
        
        List<ChatRecord> history = chatService.getHistory(userId, avatarId);
        return ResponseEntity.ok(history);
    }

    @DeleteMapping("/message/{id}")
    public ResponseEntity<Map<String, Object>> deleteMessage(
            @PathVariable Long id,
            @RequestBody DeleteRequest request) {

        log.info("删除聊天消息 - messageId:{}, userId:{}", id, request.getUserId());
        
        try {
            chatService.deleteMessage(id, request.getUserId());
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "删除成功");
            result.put("timestamp", new Date());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("删除消息失败 - messageId:{}, error:{}", id, e.getMessage(), e);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("timestamp", new Date());
            
            return ResponseEntity.badRequest().body(result);
        }
    }

    @Data
    public static class ChatRequest {
        private Long userId;
        private Long avatarId;
        private String message;
        private String timestamp;
    }

    @Data
    public static class DeleteRequest {
        private Long userId;
    }
}
