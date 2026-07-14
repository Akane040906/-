package com.example.gpspringboot.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "chat_message")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long senderId; // 发送人 ID (如果为 0 代表是系统发的)

    @Column(nullable = false)
    private String senderName; // 发送人名字

    @Column(nullable = false)
    private Long receiverId; // 接收人 ID

    @Column(nullable = false)
    private String receiverName; // 接收人名字

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content; // 聊天内容

    @Column(nullable = false)
    private Boolean isRead = false; // 是否已读

    @Column
    private Date createTime = new Date();

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}