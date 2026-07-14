package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Favorite;
import com.example.gpspringboot.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteRepository favoriteRepository;

    // 收藏 / 取消收藏 (点一下收藏，再点一下取消)
    @PostMapping("/toggle")
    public Map<String, Object> toggleFavorite(@RequestBody Favorite fav) {
        Favorite exist = favoriteRepository.findByUserIdAndBookId(fav.getUserId(), fav.getBookId());
        if (exist != null) {
            favoriteRepository.delete(exist);
            return Map.of("success", true, "message", "已取消收藏", "isFavorite", false);
        } else {
            favoriteRepository.save(fav);
            return Map.of("success", true, "message", "收藏成功！", "isFavorite", true);
        }
    }

    // 获取某人的收藏列表
    @GetMapping("/user/{userId}")
    public List<Favorite> getUserFavorites(@PathVariable Long userId) {
        return favoriteRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
}