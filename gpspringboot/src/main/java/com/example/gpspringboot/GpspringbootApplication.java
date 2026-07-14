package com.example.gpspringboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // 【核心】：开启 Spring 定时任务引擎
public class GpspringbootApplication {
    public static void main(String[] args) {
        SpringApplication.run(GpspringbootApplication.class, args);
    }
}