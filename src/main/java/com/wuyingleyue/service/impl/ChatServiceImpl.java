package com.wuyingleyue.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.wuyingleyue.entity.ChatRecord;
import com.wuyingleyue.repository.ChatRecordRepository;
import com.wuyingleyue.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatRecordRepository chatRecordRepository;

    @Value("${app.volcano.api-key}")
    private String apiKey;

    @Value("${app.volcano.api-url}")
    private String apiUrl;

    @Value("${app.volcano.model}")
    private String model;

    @Value("${app.volcano.max-context-size}")
    private int maxContextSize;

    private static final String SYSTEM_PROMPT = "你是山海经中的九尾狐角色，请你以九尾狐的角色来与我对话。";

    @Override
    public Map<String, Object> chat(Long userId, Long avatarId, String message) {
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("收到聊天请求 - userId:{}, avatarId:{}, message:{}", userId, avatarId, message);

            // 1. 保存用户消息
            saveUserMessage(userId, avatarId, message, null);

            // 2. 构建对话上下文（包含短期记忆和长期记忆）
            List<Map<String, String>> messages = buildConversationContext(userId, avatarId);

            // 3. 调用火山引擎 API
            String aiResponse = callVolcanoAI(messages);

            // 4. 保存 AI 回复
            saveAssistantMessage(userId, avatarId, aiResponse);

            // 5. 检查是否需要进行长期记忆总结
            if (shouldSummarize(userId, avatarId)) {
                summarizeConversation(userId, avatarId);
            }

            result.put("success", true);
            result.put("message", aiResponse);
            result.put("timestamp", new Date());

            log.info("AI 回复成功 - userId:{}, avatarId:{}, response:{}", userId, avatarId, aiResponse);

        } catch (Exception e) {
            log.error("聊天失败 - userId:{}, avatarId:{}, error:{}", userId, avatarId, e.getMessage(), e);
            result.put("success", false);
            result.put("message", "（我好像有点不舒服，等会儿再聊好吗？）");
            result.put("timestamp", new Date());
        }

        return result;
    }

    /**
     * 构建对话上下文（包含短期记忆和长期记忆）
     */
    private List<Map<String, String>> buildConversationContext(Long userId, Long avatarId) {
        List<Map<String, String>> messages = new ArrayList<>();
        
        // 1. 获取长期记忆（历史对话摘要）
        String longTermMemory = getLongTermMemory(userId, avatarId);
        
        // 2. 添加系统提示（包含长期记忆）
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        if (longTermMemory != null && !longTermMemory.trim().isEmpty()) {
            systemMsg.put("content", SYSTEM_PROMPT + "\n\n【历史对话回忆】\n" + longTermMemory + "\n请基于以上回忆继续与用户对话。");
        } else {
            systemMsg.put("content", SYSTEM_PROMPT);
        }
        messages.add(systemMsg);
        
        // 3. 获取最近的对话记录（短期记忆 - 最近 10 条）
        List<ChatRecord> recentRecords = chatRecordRepository.findTop10ByUserIdAndAvatarIdOrderByCreatedAtDesc(
            userId, avatarId);
        
        // 反转顺序，按时间正序排列
        Collections.reverse(recentRecords);
        
        // 添加到消息列表
        for (ChatRecord record : recentRecords) {
            if ("user".equals(record.getRole()) && record.getMessage() != null) {
                Map<String, String> msg = new HashMap<>();
                msg.put("role", "user");
                msg.put("content", record.getMessage());
                messages.add(msg);
            } else if ("assistant".equals(record.getRole()) && record.getMessage() != null) {
                Map<String, String> msg = new HashMap<>();
                msg.put("role", "assistant");
                msg.put("content", record.getMessage());
                messages.add(msg);
            }
        }
        
        log.info("构建对话上下文 - 长期记忆:{}, 短期记忆:{}条", 
                longTermMemory != null ? "有" : "无", recentRecords.size());
        return messages;
    }

    /**
     * 获取长期记忆（所有对话摘要的集合）
     */
    private String getLongTermMemory(Long userId, Long avatarId) {
        List<ChatRecord> recordsWithSummary = chatRecordRepository.findByUserIdAndAvatarIdAndSummaryIsNotNullOrderByCreatedAtAsc(
            userId, avatarId);
        
        if (recordsWithSummary.isEmpty()) {
            return null;
        }
        
        StringBuilder memoryBuilder = new StringBuilder();
        Set<String> uniqueSummaries = new HashSet<>();
        
        for (ChatRecord record : recordsWithSummary) {
            if (record.getSummary() != null && !record.getSummary().trim().isEmpty()) {
                String summary = record.getSummary().trim();
                // 去重，避免重复的摘要
                if (!uniqueSummaries.contains(summary)) {
                    uniqueSummaries.add(summary);
                    memoryBuilder.append("- ").append(summary).append("\n");
                }
            }
        }
        
        return memoryBuilder.length() > 0 ? memoryBuilder.toString().trim() : null;
    }

    /**
     * 调用火山引擎 AI API
     */
    private String callVolcanoAI(List<Map<String, String>> messages) throws Exception {
        // 验证 messages 不为空且每个 message 都有 content
        if (messages == null || messages.isEmpty()) {
            throw new IllegalArgumentException("messages 不能为空");
        }
        
        for (int i = 0; i < messages.size(); i++) {
            Map<String, String> msg = messages.get(i);
            if (!msg.containsKey("content") || msg.get("content") == null || msg.get("content").trim().isEmpty()) {
                log.error("第{}条消息缺少 content 字段：{}", i, msg);
                throw new IllegalArgumentException("第" + i + "条消息缺少有效的 content 字段");
            }
        }
        
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", 200);
        requestBody.put("temperature", 0.7);

        HttpPost post = new HttpPost(apiUrl);
        post.setHeader("Content-Type", "application/json");
        post.setHeader("Authorization", "Bearer " + apiKey);
        post.setEntity(new StringEntity(requestBody.toJSONString(), ContentType.APPLICATION_JSON));

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            return httpClient.execute(post, response -> {
                int code = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                
                log.info("火山引擎 API 响应 - status:{}, body:{}", code, responseBody);
                
                if (code != 200) {
                    throw new RuntimeException("火山引擎 API 调用失败：" + responseBody);
                }
                
                JSONObject jsonResponse = JSON.parseObject(responseBody);
                JSONArray choices = jsonResponse.getJSONArray("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    JSONObject firstChoice = choices.getJSONObject(0);
                    JSONObject messageObj = firstChoice.getJSONObject("message");
                    return messageObj.getString("content");
                }
                
                throw new RuntimeException("未找到 AI 回复内容");
            });
        }
    }

    @Override
    @Transactional
    public void saveUserMessage(Long userId, Long avatarId, String message, String response) {
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setAvatarId(avatarId);
        record.setMessage(message);
        record.setRole("user");
        record.setResponse(response);
        chatRecordRepository.save(record);
    }

    @Override
    @Transactional
    public void saveAssistantMessage(Long userId, Long avatarId, String message) {
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setAvatarId(avatarId);
        record.setMessage(message);
        record.setRole("assistant");
        chatRecordRepository.save(record);
    }

    /**
     * 判断是否需要总结对话（每 10 条对话总结一次）
     */
    private boolean shouldSummarize(Long userId, Long avatarId) {
        List<ChatRecord> allRecords = chatRecordRepository.findByUserIdAndAvatarIdOrderByCreatedAtAsc(
            userId, avatarId);
        return allRecords.size() > 0 && allRecords.size() % 10 == 0;
    }

    @Override
    @Transactional
    public void summarizeConversation(Long userId, Long avatarId) {
        try {
            log.info("开始总结对话 - userId:{}, avatarId:{}", userId, avatarId);

            // 获取所有对话记录
            List<ChatRecord> allRecords = chatRecordRepository.findByUserIdAndAvatarIdOrderByCreatedAtAsc(
                userId, avatarId);

            if (allRecords.isEmpty()) {
                return;
            }

            // 构建总结文本
            StringBuilder conversationText = new StringBuilder();
            for (ChatRecord record : allRecords) {
                if ("user".equals(record.getRole())) {
                    conversationText.append("用户：").append(record.getMessage()).append("\n");
                } else if (record.getResponse() != null) {
                    conversationText.append("助手：").append(record.getResponse()).append("\n");
                }
            }

            // 获取已有的长期记忆（避免重复总结相同内容）
            String existingMemory = getLongTermMemory(userId, avatarId);
            
            // 调用 AI 进行增量总结
            List<Map<String, String>> summaryMessages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个专业的对话总结助手。请总结以下对话的关键信息，包括：用户的喜好、重要事件、共同话题等。要求简洁明了，不超过 100 字。");
            summaryMessages.add(systemMsg);

            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            if (existingMemory != null && !existingMemory.trim().isEmpty()) {
                userMsg.put("content", "已有记忆：" + existingMemory + "\n\n新增对话：" + conversationText.toString() + "\n\n请结合已有记忆，给出完整的总结：");
            } else {
                userMsg.put("content", conversationText.toString() + "\n\n请总结以上对话的关键信息：");
            }
            summaryMessages.add(userMsg);

            String summary = callVolcanoAI(summaryMessages);

            // 创建新的摘要记录（而不是更新最后一条）
            ChatRecord summaryRecord = new ChatRecord();
            summaryRecord.setUserId(userId);
            summaryRecord.setAvatarId(avatarId);
            summaryRecord.setMessage("[对话摘要] 第" + (allRecords.size() / 10) + "阶段");
            summaryRecord.setRole("system");
            summaryRecord.setSummary(summary);
            chatRecordRepository.save(summaryRecord);

            log.info("对话总结完成：{}", summary);

        } catch (Exception e) {
            log.error("对话总结失败：{}", e.getMessage(), e);
        }
    }

    @Override
    public List<ChatRecord> getHistory(Long userId, Long avatarId) {
        log.info("查询历史对话 - userId:{}, avatarId:{}", userId, avatarId);
        return chatRecordRepository.findByUserIdAndAvatarIdOrderByCreatedAtAsc(userId, avatarId);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId, Long userId) {
        log.info("删除聊天消息 - messageId:{}, userId:{}", messageId, userId);
        
        ChatRecord record = chatRecordRepository.findById(messageId)
            .orElseThrow(() -> new RuntimeException("消息不存在"));
        
        // 验证是否属于该用户
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此消息");
        }
        
        chatRecordRepository.deleteById(messageId);
        log.info("删除消息成功 - messageId:{}", messageId);
    }

}
