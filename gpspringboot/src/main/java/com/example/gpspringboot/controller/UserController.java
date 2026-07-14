package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.User;
import com.example.gpspringboot.model.Book;
import com.example.gpspringboot.model.ChatMessage;
import com.example.gpspringboot.model.Comment;
import com.example.gpspringboot.repository.UserRepository;
import com.example.gpspringboot.repository.BookRepository;
import com.example.gpspringboot.repository.ChatMessageRepository;
import com.example.gpspringboot.repository.CommentRepository;
// 【核心引入】：导入敏感词检测工具类
import com.example.gpspringboot.utils.SensitiveWordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired private UserRepository userRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private ChatMessageRepository chatMessageRepository;
    @Autowired private CommentRepository commentRepository;

    @GetMapping("/list")
    public List<User> getAllUsers() { return userRepository.findAll(); }

    @PostMapping("/update")
    public Map<String, Object> updateProfile(@RequestBody Map<String, Object> request) {
        Long id = Long.parseLong(request.get("id").toString());
        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String newName = request.get("name").toString().trim();
            String bio = request.get("bio") != null ? request.get("bio").toString().trim() : "";

            // 【核心修改】：在保存前，对新昵称和新简介进行敏感词强制检测
            List<String> badWords = SensitiveWordUtil.check(newName + " " + bio);
            if (!badWords.isEmpty()) {
                return Map.of(
                        "success", false,
                        "message", "个人资料包含违禁词汇 [" + String.join(", ", badWords) + "]，请修改后提交！"
                );
            }

            user.setName(newName);
            user.setBio(bio);

            if (request.get("password") != null && !request.get("password").toString().trim().isEmpty()) {
                String newPwd = request.get("password").toString().trim();
                user.setPassword(DigestUtils.md5DigestAsHex(newPwd.getBytes(StandardCharsets.UTF_8)));
            }

            String newAvatar = user.getAvatar();
            if (request.get("avatar") != null && !request.get("avatar").toString().isEmpty()) {
                newAvatar = request.get("avatar").toString();
                user.setAvatar(newAvatar);
            }
            userRepository.save(user);

            // 同步更新评论、聊天记录等关联信息中的昵称和头像
            List<Comment> userComments = commentRepository.findByUserId(user.getId());
            for (Comment c : userComments) { c.setUserName(newName); c.setUserAvatar(newAvatar); }
            commentRepository.saveAll(userComments);

            List<ChatMessage> sentMsgs = chatMessageRepository.findBySenderId(user.getId());
            for (ChatMessage msg : sentMsgs) msg.setSenderName(newName);
            chatMessageRepository.saveAll(sentMsgs);

            List<ChatMessage> recvMsgs = chatMessageRepository.findByReceiverId(user.getId());
            for (ChatMessage msg : recvMsgs) msg.setReceiverName(newName);
            chatMessageRepository.saveAll(recvMsgs);

            if (Integer.valueOf(1).equals(user.getRole())) {
                List<Book> books = bookRepository.findByMerchantId(user.getId());
                for (Book book : books) book.setAuthor(newName + " (商家直发)");
                bookRepository.saveAll(books);
            }
            return Map.of("success", true, "message", "资料与全局头像更新成功！");
        }
        return Map.of("success", false, "message", "用户不存在");
    }

    @PostMapping("/applyMerchant")
    public Map<String, Object> applyMerchant(@RequestBody Map<String, Object> request) {
        Long id = Long.parseLong(request.get("userId").toString());
        String shopName = request.get("shopName").toString().trim();

        // 【核心修改】：申请商家时，也要检测店名是否违规
        List<String> badWords = SensitiveWordUtil.check(shopName);
        if (!badWords.isEmpty()) {
            return Map.of("success", false, "message", "店名包含违禁词汇，请修改！");
        }

        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setRole(1); user.setName(shopName); userRepository.save(user);

            List<ChatMessage> sentMsgs = chatMessageRepository.findBySenderId(user.getId());
            for (ChatMessage msg : sentMsgs) msg.setSenderName(shopName);
            chatMessageRepository.saveAll(sentMsgs);

            List<ChatMessage> recvMsgs = chatMessageRepository.findByReceiverId(user.getId());
            for (ChatMessage msg : recvMsgs) msg.setReceiverName(shopName);
            chatMessageRepository.saveAll(recvMsgs);

            List<Book> books = bookRepository.findByMerchantId(user.getId());
            for (Book book : books) book.setAuthor(shopName + " (商家直发)");
            bookRepository.saveAll(books);

            return Map.of("success", true, "message", "申请成功！");
        }
        return Map.of("success", false, "message", "用户不存在");
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return Map.of("success", true, "id", user.getId(), "name", user.getName(), "avatar", user.getAvatar() != null ? user.getAvatar() : "", "role", user.getRole(), "status", user.getStatus(), "bio", user.getBio() != null ? user.getBio() : "", "banReason", user.getBanReason() != null ? user.getBanReason() : "");
        }
        return Map.of("success", false, "message", "该用户不存在");
    }

    @PostMapping("/admin/punish")
    public Map<String, Object> punishUser(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Integer action = Integer.parseInt(request.get("action").toString());
            String reason = request.get("reason") != null ? request.get("reason").toString() : "";

            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (action == 0) {
                    user.setStatus(0); user.setBanReason(reason);
                    if (Integer.valueOf(1).equals(user.getRole())) {
                        List<Book> books = bookRepository.findByMerchantId(user.getId());
                        for (Book b : books) { if (b.getStatus() == 1) b.setStatus(2); }
                        bookRepository.saveAll(books);
                    }
                } else {
                    user.setStatus(1); user.setBanReason("");
                    if (Integer.valueOf(1).equals(user.getRole())) {
                        List<Book> books = bookRepository.findByMerchantId(user.getId());
                        for (Book b : books) { if (b.getStatus() == 2) b.setStatus(1); }
                        bookRepository.saveAll(books);
                    }
                }
                userRepository.save(user);
                return Map.of("success", true, "message", action == 1 ? "解封成功" : "封禁成功");
            }
            return Map.of("success", false, "message", "用户不存在");
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败");
        }
    }
}