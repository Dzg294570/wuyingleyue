package com.wuyingleyue.controller;

import com.wuyingleyue.entity.Image;
import com.wuyingleyue.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@CrossOrigin("*") // 解决跨域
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
        return imageService.uploadImage(file);
    }

    // 删除图片
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        imageService.deleteImage(id);
    }
}