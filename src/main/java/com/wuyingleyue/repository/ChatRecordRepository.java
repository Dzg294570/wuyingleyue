package com.wuyingleyue.repository;

import com.wuyingleyue.entity.ChatRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatRecordRepository extends JpaRepository<ChatRecord, Long> {

    List<ChatRecord> findByUserIdAndAvatarIdOrderByCreatedAtAsc(Long userId, Long avatarId);

    List<ChatRecord> findTop10ByUserIdAndAvatarIdOrderByCreatedAtDesc(Long userId, Long avatarId);

    List<ChatRecord> findByUserIdAndAvatarIdAndRoleOrderByCreatedAtDesc(
        Long userId, Long avatarId, String role);

    List<ChatRecord> findByUserIdAndAvatarIdAndSummaryIsNotNullOrderByCreatedAtAsc(
        Long userId, Long avatarId);
}
