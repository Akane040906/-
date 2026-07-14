package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.ChatMessage;
import com.example.gpspringboot.model.User;
import com.example.gpspringboot.repository.ChatMessageRepository;
import com.example.gpspringboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired private ChatMessageRepository chatMessageRepository;
    @Autowired private UserRepository userRepository;

    @PostMapping("/send")
    public Map<String, Object> sendMessage(@RequestBody ChatMessage msg) {
        // 补充时间和未读状态，防止数据库录入空值
        if (msg.getCreateTime() == null) msg.setCreateTime(new Date());
        if (msg.getIsRead() == null) msg.setIsRead(false);

        chatMessageRepository.save(msg);

        // 【核心防崩溃修复1】：必须将保存后的 msg 放到 "data" 里返回给前端！
        // 否则前端 push(undefined) 会导致整个聊天弹窗白屏死机关不掉！
        return Map.of("success", true, "data", msg);
    }

    @GetMapping("/history")
    // 【核心防空白修复2】：参数名必须是 userId 和 targetId，严格与前端对齐！
    // 否则前端拉取记录时会报 400 错误，导致点开私聊窗口什么都没有！
    public List<ChatMessage> getHistory(@RequestParam Long userId, @RequestParam Long targetId) {
        List<ChatMessage> history = chatMessageRepository.findChatHistory(userId, targetId);
        boolean changed = false;
        for (ChatMessage m : history) {
            if (m.getReceiverId().equals(userId) && (m.getIsRead() == null || !m.getIsRead())) {
                m.setIsRead(true);
                changed = true;
            }
        }
        if (changed) chatMessageRepository.saveAll(history);
        return history;
    }

    @GetMapping("/conversations/{userId}")
    public List<Map<String, Object>> getConversations(@PathVariable Long userId) {
        List<ChatMessage> allMsgs = chatMessageRepository.findAllUserMessages(userId);
        Map<Long, ChatMessage> latestMsgMap = new LinkedHashMap<>();
        Map<Long, Long> unreadCountMap = new HashMap<>();

        for (ChatMessage msg : allMsgs) {
            Long contactId;
            if (msg.getSenderId().longValue() == userId.longValue()) {
                contactId = msg.getReceiverId();
            } else {
                contactId = msg.getSenderId();
            }

            if (!latestMsgMap.containsKey(contactId)) {
                latestMsgMap.put(contactId, msg);
                unreadCountMap.put(contactId, 0L);
            }
            if (msg.getReceiverId().longValue() == userId.longValue() && (msg.getIsRead() == null || !msg.getIsRead())) {
                unreadCountMap.put(contactId, unreadCountMap.get(contactId) + 1);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Long contactId : latestMsgMap.keySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("contactId", contactId);

            if (contactId == 0L) {
                map.put("contactName", "系统监控中心");
                map.put("contactRole", 2);
                map.put("contactAvatar", "");
            } else {
                Optional<User> uOpt = userRepository.findById(contactId);
                if (uOpt.isPresent()) {
                    User u = uOpt.get();
                    map.put("contactName", u.getName() != null ? u.getName() : "未命名用户");
                    map.put("contactRole", u.getRole());
                    map.put("contactAvatar", u.getAvatar() != null ? u.getAvatar() : "");
                } else {
                    map.put("contactName", "已注销用户");
                    map.put("contactRole", 0);
                    map.put("contactAvatar", "");
                }
            }

            map.put("latestMessage", latestMsgMap.get(contactId).getContent());
            map.put("latestTime", latestMsgMap.get(contactId).getCreateTime());
            map.put("unreadCount", unreadCountMap.get(contactId));
            result.add(map);
        }
        return result;
    }
}