package com.wuyingleyue.service.impl;

import com.wuyingleyue.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Value("${app.upload.path}")
    private String uploadPath;

    @Override
    public String saveFile(MultipartFile file) throws IOException {
        // 创建存储目录
        File uploadDir = getUploadDir();
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 生成唯一文件名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

        // 保存文件
        File destFile = new File(uploadDir, uniqueFileName);
        file.transferTo(destFile);

        return uniqueFileName;
    }

    @Override
    public boolean deleteFile(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.delete();
    }

    @Override
    public File getUploadDir() {
        return new File(uploadPath);
    }
}