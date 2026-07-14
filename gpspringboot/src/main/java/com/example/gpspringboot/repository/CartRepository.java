package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CartRepository extends JpaRepository<CartItem, Long> {
    // 查某个买家购物车里的所有商品
    List<CartItem> findByUserId(Long userId);

    // 查某个买家是不是已经把某本书加进过购物车了
    CartItem findByUserIdAndBookId(Long userId, Long bookId);
}