package com.wuyingleyue.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "chat_records")
@NoArgsConstructor
public class ChatRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long avatarId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false, length = 10)
    private String role;  // "user" 或 "assistant"

    @Column(columnDefinition = "TEXT")
    private String response;  // 仅当 role="user" 时存储 AI 回复

    @Column
    private Long responseToId;  // 关联的消息 ID（AI 回复指向用户消息）

    @Column(length = 500)
    private String summary;  // 对话摘要（用于长期记忆）

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
