package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
    // 基础的增删改查即可
}