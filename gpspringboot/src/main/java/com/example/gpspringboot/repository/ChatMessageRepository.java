package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    @Query("SELECT c FROM ChatMessage c WHERE (c.senderId = ?1 AND c.receiverId = ?2) OR (c.senderId = ?2 AND c.receiverId = ?1) ORDER BY c.createTime ASC")
    List<ChatMessage> findChatHistory(Long user1, Long user2);

    @Query("SELECT c FROM ChatMessage c WHERE c.senderId = ?1 OR c.receiverId = ?1 ORDER BY c.createTime DESC")
    List<ChatMessage> findAllUserMessages(Long userId);

    // 【新增】：为了改名时能瞬间找到他发过、收过的所有消息！
    List<ChatMessage> findBySenderId(Long senderId);
    List<ChatMessage> findByReceiverId(Long receiverId);
}