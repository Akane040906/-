package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByMerchantId(Long merchantId);

    // 【新增】：按分类进行分页查询
    Page<Book> findByCategory(String category, Pageable pageable);

    // 【新增】：直接从数据库提取销量排名前5的图书，供首页轮转大屏使用！
    List<Book> findTop5ByOrderBySalesDesc();
}