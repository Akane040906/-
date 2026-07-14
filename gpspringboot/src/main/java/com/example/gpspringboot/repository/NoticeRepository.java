package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    // 公告是全局的，不需要按 userId 查询，保留空的默认 JPA 接口即可
}