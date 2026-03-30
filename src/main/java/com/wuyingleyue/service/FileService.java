package com.wuyingleyue.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

public interface FileService {
    /**
     * 保存文件到本地
     * @param file 上传的文件
     * @return 保存的文件名
     * @throws IOException
     */
    String saveFile(MultipartFile file) throws IOException;

    /**
     * 删除本地文件
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    boolean deleteFile(String filePath);

    /**
     * 获取文件存储目录
     * @return 文件存储目录
     */
    File getUploadDir();
}