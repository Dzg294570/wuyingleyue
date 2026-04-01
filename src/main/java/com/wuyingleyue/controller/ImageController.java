package com.wuyingleyue.controller;

import com.wuyingleyue.entity.Image;
import com.wuyingleyue.service.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@CrossOrigin("*") // 解决跨域
@Slf4j
public class ImageController {

    private final ImageService imageService;

    // 获取所有图片
    @GetMapping
    public List<Image> getAll() {
        return imageService.getAllImages();
    }

    // 上传图片（插入数据库）
    @PostMapping("/upload")
    public Image upload(@RequestParam("file") MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        long fileSize = file.getSize();
        if (file.isEmpty()) {
            log.warn("上传的文件为空");
            throw new IllegalArgumentException("上传的文件不能为空");
        }
        try {
            Image image = imageService.uploadImage(file);
            log.info("图片上传成功：{}, ID: {}", fileName, image.getId());
            return image;
        } catch (Exception e) {
            log.error("图片上传失败：{} - {}", e.getClass().getName(), e.getMessage(), e);
            throw e;
        }
    }

    // 删除图片
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        imageService.deleteImage(id);
    }
}