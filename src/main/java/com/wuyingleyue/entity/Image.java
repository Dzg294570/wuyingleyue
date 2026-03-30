package com.wuyingleyue.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "images") // 匹配表名
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;           // 图片原名
    private String fileName;       // 存储文件名（唯一）
    private String filePath;       // 文件路径
    private Long fileSize;         // 文件大小
    private String fileType;       // 文件类型
    private String description;    // 描述

    @Column(nullable = false)
    private LocalDateTime uploadTime;

    @PrePersist
    public void preSave() {
        this.uploadTime = LocalDateTime.now();
    }
}