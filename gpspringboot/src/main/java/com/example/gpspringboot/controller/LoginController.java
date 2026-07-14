package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.User;
import com.example.gpspringboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        if (request.getPhoneNumber() == null || request.getPassword() == null) {
            return Map.of("success", false, "message", "手机号或密码不能为空");
        }

        // 强力去除前端输入时可能带入的隐藏空格
        String phone = request.getPhoneNumber().trim();
        String rawPwd = request.getPassword().trim();

        Optional<User> userOpt = userRepository.findByPhoneNumber(phone);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // 【终极安全修复】：强制使用 UTF-8 编码，防止跨平台乱码！
            String encryptedPwd = DigestUtils.md5DigestAsHex(rawPwd.getBytes(StandardCharsets.UTF_8));

            // 双重校验：完全匹配 MD5 密文，或者向下兼容老用户的明文密码
            if (encryptedPwd.equals(user.getPassword()) || rawPwd.equals(user.getPassword())) {
                if (user.getStatus() != null && user.getStatus() == 0) {
                    return Map.of("success", false, "message", "您的账号已被系统封禁！");
                }
                return Map.of("success", true, "message", "登录成功",
                        "userId", user.getId(), "name", user.getName(),
                        "role", user.getRole(), "avatar", user.getAvatar() != null ? user.getAvatar() : "");
            }
        }
        return Map.of("success", false, "message", "手机号或密码错误");
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest request) {
        String phone = request.getPhoneNumber().trim();
        String rawPwd = request.getPassword().trim();

        if (userRepository.findByPhoneNumber(phone).isPresent()) {
            return Map.of("success", false, "message", "该手机号已注册");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setPhoneNumber(phone);

        // 注册时强制转为 UTF-8 的 MD5 存储
        user.setPassword(DigestUtils.md5DigestAsHex(rawPwd.getBytes(StandardCharsets.UTF_8)));

        userRepository.save(user);
        return Map.of("success", true, "message", "注册成功");
    }

    public static class LoginRequest {
        private String phoneNumber;
        private String password;
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String name;
        private String phoneNumber;
        private String password;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}