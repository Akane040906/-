package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.CartItem;
import com.example.gpspringboot.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartRepository cartRepository;

    // 1. 添加到购物车
    @PostMapping("/add")
    public Map<String, Object> addToCart(@RequestBody CartItem cartItem) {
        // 先查查购物车里是不是已经有这本书了
        CartItem existItem = cartRepository.findByUserIdAndBookId(cartItem.getUserId(), cartItem.getBookId());

        if (existItem != null) {
            // 如果有了，数量直接 +1
            existItem.setQuantity(existItem.getQuantity() + 1);
            cartRepository.save(existItem);
        } else {
            // 如果没有，作为新商品加入，默认数量1
            cartItem.setQuantity(1);
            cartRepository.save(cartItem);
        }
        return Map.of("success", true, "message", "已成功加入购物车！");
    }

    // 2. 获取某人的购物车列表
    @GetMapping("/user/{userId}")
    public List<CartItem> getCartList(@PathVariable Long userId) {
        return cartRepository.findByUserId(userId);
    }

    // 3. 从购物车移出商品
    @PostMapping("/remove")
    public Map<String, Object> removeCartItem(@RequestBody Map<String, Long> request) {
        Long id = request.get("id");
        cartRepository.deleteById(id);
        return Map.of("success", true, "message", "已移出购物车");
    }
}