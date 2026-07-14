package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Date;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    List<Order> findByMerchantId(Long merchantId);

    // 【新增】：专供定时清理引擎使用的过期查询接口
    List<Order> findByStatusAndExpireTimeBefore(Integer status, Date time);
}