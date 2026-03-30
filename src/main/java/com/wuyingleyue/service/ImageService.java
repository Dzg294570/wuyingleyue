package com.wuyingleyue.service;

import com.wuyingleyue.entity.Image;
import com.wuyingleyue.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageRepository imageRepository;

    @Value("${app.upload.path}")
    private String uploadPath;

    // ======================================
    // ✅ 上传图片 + 插入数据库
    // ======================================
    public Image uploadImage(MultipartFile file) throws IOException {
        // 1. 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uuidFileName = UUID.randomUUID() + suffix;

        // 2. 保存到本地
        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();
        File dest = new File(dir, uuidFileName);
        file.transferTo(dest);

        // 3. ✅ 构建图片信息 → 插入数据库
        Image image = new Image();
        image.setName(originalFilename);
        image.setFileName(uuidFileName);
        image.setFilePath(dest.getAbsolutePath());
        image.setFileSize(file.getSize());
        image.setFileType(file.getContentType());
        image.setDescription("相册上传");

        // 4. 保存到数据库
        return imageRepository.save(image);
    }

    // ======================================
    // 获取所有图片
    // ======================================
    public List<Image> getAllImages() {
        return imageRepository.findAll();
    }

    // ======================================
    // 删除图片（数据库 + 本地文件）
    // ======================================
    public void deleteImage(Long id) {
        imageRepository.findById(id).ifPresent(img -> {
            // 删除本地文件
            new File(img.getFilePath()).delete();
            // 删除数据库记录
            imageRepository.deleteById(id);
        });
    }
}