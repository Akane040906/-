package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA 会自动实现这个方法
    // 我们用它来检查手机号是否已被注册
    Optional<User> findByPhoneNumber(String phoneNumber);
}