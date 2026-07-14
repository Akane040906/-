package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Book;
import com.example.gpspringboot.model.ChatMessage;
import com.example.gpspringboot.repository.BookRepository;
import com.example.gpspringboot.repository.ChatMessageRepository;
import com.example.gpspringboot.utils.SensitiveWordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
public class BookController {
    @Autowired private BookRepository bookRepository;
    @Autowired private ChatMessageRepository chatMessageRepository;

    @PostMapping("/add")
    public Map<String, Object> addBook(@RequestBody Book book) {
        List<String> badWords = SensitiveWordUtil.check(book.getTitle() + book.getDescription());
        if (!badWords.isEmpty()) return Map.of("success", false, "message", "图书信息包含违禁词 [" + String.join(", ", badWords) + "]，请修改！");

        // 【核心修复】：如果是全新发布的商品（非修改），强制销量清零重算，绝对防止销量串台！
        if (book.getId() == null) {
            book.setSales(0);
        }

        bookRepository.save(book);
        return Map.of("success", true, "message", "图书保存成功！");
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteBook(@PathVariable Long id) {
        bookRepository.deleteById(id);
        return Map.of("success", true, "message", "图书已成功下架！");
    }

    @PostMapping("/admin/ban/{id}")
    public Map<String, Object> adminBanBook(@PathVariable Long id) {
        Optional<Book> bookOpt = bookRepository.findById(id);
        if (bookOpt.isPresent()) {
            Book b = bookOpt.get();
            b.setStatus(0);
            bookRepository.save(b);

            ChatMessage sysMsg = new ChatMessage();
            sysMsg.setSenderId(0L);
            sysMsg.setSenderName("系统提示");
            sysMsg.setReceiverId(b.getMerchantId());
            sysMsg.setReceiverName("商家");
            sysMsg.setContent("您的商品《" + b.getTitle() + "》因涉嫌违规已被系统下架。如有异议，请前往商品管理库提交申诉。");
            sysMsg.setCreateTime(new Date());
            sysMsg.setIsRead(false);
            chatMessageRepository.save(sysMsg);

            return Map.of("success", true, "message", "已强制下架并通知商家");
        }
        return Map.of("success", false, "message", "操作失败：商品不存在");
    }

    @GetMapping("/list")
    public List<Book> getAllBooks() { return bookRepository.findAll(); }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) { return bookRepository.findById(id).orElse(null); }

    @GetMapping("/merchant/{merchantId}")
    public List<Book> getMerchantBooks(@PathVariable Long merchantId) { return bookRepository.findByMerchantId(merchantId); }

    @GetMapping("/top5")
    public List<Book> getTop5Books() { return bookRepository.findTop5ByOrderBySalesDesc(); }

    @GetMapping("/page")
    public Page<Book> getBooksPage(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "8") int size, @RequestParam(required = false) String category) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id"));
        if (category != null && !category.isEmpty() && !"全部".equals(category)) {
            return bookRepository.findByCategory(category, pageable);
        }
        return bookRepository.findAll(pageable);
    }
}