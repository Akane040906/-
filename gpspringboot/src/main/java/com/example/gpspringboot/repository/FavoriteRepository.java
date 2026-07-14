package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreateTimeDesc(Long userId);
    Favorite findByUserIdAndBookId(Long userId, Long bookId);
}