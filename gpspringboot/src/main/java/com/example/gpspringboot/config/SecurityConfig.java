package com.example.gpspringboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // 1. 告诉 Spring 我们要使用 BCryptPasswordEncoder 来加密密码
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. (重要!) 配置安全规则
    // 否则 Spring Security 会默认锁定所有接口
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 禁用 CSRF 保护 (因为我们是前后端分离的 API)
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz
                        // 允许所有 /api/ 开头的请求 (包括 /api/login 和 /api/register)
                        .requestMatchers("/api/**").permitAll()
                        // 其他所有请求也暂时允许
                        .anyRequest().permitAll()
                );
        return http.build();
    }
}