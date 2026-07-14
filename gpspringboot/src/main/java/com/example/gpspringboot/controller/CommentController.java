package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Comment;
import com.example.gpspringboot.model.Order;
import com.example.gpspringboot.model.Book;
import com.example.gpspringboot.repository.CommentRepository;
import com.example.gpspringboot.repository.OrderRepository;
import com.example.gpspringboot.repository.BookRepository;
import com.example.gpspringboot.utils.SensitiveWordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired private CommentRepository commentRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private BookRepository bookRepository;

    @PostMapping("/add")
    public Map<String, Object> addComment(@RequestBody Comment comment) {
        List<String> badWords = SensitiveWordUtil.check(comment.getContent());
        if (!badWords.isEmpty()) {
            return Map.of("success", false, "message", "评价包含违禁词汇 [" + String.join(", ", badWords) + "]，已被系统阻止，请修改！");
        }

        comment.setCreateTime(new Date());
        commentRepository.save(comment);

        List<Order> orders = orderRepository.findByUserId(comment.getUserId());
        for (Order order : orders) {
            if (order.getBookId().equals(comment.getBookId()) && order.getStatus() == 2) {
                order.setStatus(3);
                orderRepository.save(order);
            }
        }
        return Map.of("success", true, "message", "评价成功");
    }

    @GetMapping("/book/{bookId}")
    public List<Comment> getBookComments(@PathVariable Long bookId) {
        return commentRepository.findByBookIdOrderByCreateTimeDesc(bookId);
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteComment(@PathVariable Long id) {
        List<Comment> children = commentRepository.findByParentId(id);
        if (!children.isEmpty()) {
            commentRepository.deleteAll(children);
        }
        commentRepository.deleteById(id);

        return Map.of("success", true, "message", "评论及关联回复已成功删除");
    }

    @GetMapping("/merchant/{merchantId}")
    public List<Comment> getMerchantComments(@PathVariable Long merchantId) {
        List<Book> books = bookRepository.findByMerchantId(merchantId);
        List<Comment> result = new ArrayList<>();
        for(Book b : books) {
            List<Comment> allCommentsForBook = commentRepository.findByBookIdOrderByCreateTimeDesc(b.getId());
            for (Comment c : allCommentsForBook) {
                // 【核心修复】：过滤掉商家自己的回复，后台只展示买家的评价！
                if (!c.getUserId().equals(merchantId)) {
                    result.add(c);
                }
            }
        }
        result.sort((c1, c2) -> c2.getCreateTime().compareTo(c1.getCreateTime()));
        return result;
    }
}