package com.wuyingleyue.repository;

import com.wuyingleyue.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
    // 可以添加自定义查询方法
}