package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Report;
import com.example.gpspringboot.model.Book;
import com.example.gpspringboot.model.Comment;
import com.example.gpspringboot.model.ChatMessage;
import com.example.gpspringboot.repository.ReportRepository;
import com.example.gpspringboot.repository.BookRepository;
import com.example.gpspringboot.repository.UserRepository;
import com.example.gpspringboot.repository.CommentRepository;
import com.example.gpspringboot.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    @Autowired private ReportRepository reportRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CommentRepository commentRepository;
    @Autowired private ChatMessageRepository chatMessageRepository;

    private List<String> checkSensitiveWords(String text) {
        List<String> foundWords = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) return foundWords;
        List<String> badWordsList = Arrays.asList("傻逼", "弱智", "脑残", "死妈", "垃圾", "贱人", "畜生", "尼玛", "操你", "滚蛋", "毒品", "枪支", "色情", "代考");
        for (String bad : badWordsList) { if (text.contains(bad)) foundWords.add(bad); }
        return foundWords;
    }

    @PostMapping("/add")
    public Map<String, Object> addReport(@RequestBody Report report) {
        List<String> badWords = checkSensitiveWords(report.getReason());
        if (!badWords.isEmpty()) return Map.of("success", false, "message", "内容包含违禁词 [" + String.join(", ", badWords) + "]，请修改！");

        report.setStatus(0);
        report.setCreateTime(new Date());
        reportRepository.save(report);
        return Map.of("success", true, "message", "申请已提交，等待管理员核实");
    }

    @GetMapping("/list")
    public List<Report> getAllReports() {
        List<Report> list = reportRepository.findAll();
        list.sort((r1, r2) -> r2.getCreateTime().compareTo(r1.getCreateTime()));
        return list;
    }

    @PostMapping("/handle")
    public Map<String, Object> handleReport(@RequestBody Map<String, Object> request) {
        Long id = Long.parseLong(request.get("reportId").toString());
        Integer action = Integer.parseInt(request.get("action").toString());
        Report report = reportRepository.findById(id).orElse(null);

        if (report != null) {
            report.setStatus(action);
            reportRepository.save(report);

            if ("BOOK".equals(report.getType())) {
                bookRepository.findById(report.getTargetId()).ifPresent(b -> {
                    if (action == 2) {
                        b.setStatus(0);
                        ChatMessage sysMsg = new ChatMessage();
                        sysMsg.setSenderId(0L); sysMsg.setSenderName("系统提示");
                        sysMsg.setReceiverId(b.getMerchantId()); sysMsg.setReceiverName("商家");
                        sysMsg.setContent("您的商品《" + b.getTitle() + "》因违规被系统下架。如有异议，请在商品管理中申诉。");
                        sysMsg.setCreateTime(new Date()); sysMsg.setIsRead(false);
                        chatMessageRepository.save(sysMsg);
                    }
                    if (action == 5) b.setStatus(1);
                    bookRepository.save(b);
                });
            }
            if ("USER_APPEAL".equals(report.getType())) {
                userRepository.findById(report.getTargetId()).ifPresent(u -> {
                    if (action == 5) {
                        u.setStatus(1);
                        u.setBanReason("");
                        if (u.getRole() == 1) {
                            List<Book> books = bookRepository.findByMerchantId(u.getId());
                            for (Book b : books) { if (b.getStatus() == 2) b.setStatus(1); }
                            bookRepository.saveAll(books);
                        }
                        userRepository.save(u);
                    }
                });
            }
            if ("USER_AVATAR".equals(report.getType()) || "USER_NAME".equals(report.getType())) {
                if (action == 2) {
                    userRepository.findById(report.getTargetId()).ifPresent(u -> {
                        u.setStatus(0);
                        u.setBanReason("涉嫌违规：个人资料/昵称不合规");
                        if (u.getRole() == 1) {
                            List<Book> books = bookRepository.findByMerchantId(u.getId());
                            for (Book b : books) { if (b.getStatus() == 1) b.setStatus(2); }
                            bookRepository.saveAll(books);
                        }
                        userRepository.save(u);
                    });
                }
            }
            if ("COMMENT".equals(report.getType())) {
                if (action == 2) {
                    Long commentId = report.getTargetId();
                    List<Comment> children = commentRepository.findByParentId(commentId);
                    if (!children.isEmpty()) { commentRepository.deleteAll(children); }
                    commentRepository.findById(commentId).ifPresent(c -> commentRepository.delete(c));
                }
            }
            return Map.of("success", true, "message", "裁决处理成功");
        }
        return Map.of("success", false, "message", "处理失败");
    }

    @PostMapping("/appeal")
    // 【核心修复】：使用 Map<String, Object> 避免 JSON 数字转换导致 ClassCastException
    public Map<String, Object> appealReport(@RequestBody Map<String, Object> request) {
        if (request.get("bookId") == null) {
            return Map.of("success", false, "message", "缺少商品ID");
        }

        Long targetId = Long.parseLong(request.get("bookId").toString());
        String appealContent = request.get("appealContent") != null ? request.get("appealContent").toString() : "";
        String appealImage = request.get("appealImage") != null ? request.get("appealImage").toString() : "";

        List<Report> all = reportRepository.findAll();
        for(Report r : all) {
            if("BOOK".equals(r.getType()) && r.getTargetId().equals(targetId) && r.getStatus() == 2) {
                r.setAppealContent(appealContent);
                r.setAppealImage(appealImage);
                r.setStatus(4);
                reportRepository.save(r);
                return Map.of("success", true, "message", "申诉材料已提交！");
            }
        }

        // 兜底生成直接下架的申诉案件
        Optional<Book> bookOpt = bookRepository.findById(targetId);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            Report newReport = new Report();
            newReport.setType("BOOK");
            newReport.setTargetId(targetId);
            newReport.setTargetName(book.getTitle());
            newReport.setReporterId(0L);
            newReport.setReporterName("系统查处");
            newReport.setReason("管理员强制下架");
            newReport.setStatus(4); // 4代表已直接推进到"已申诉"阶段
            newReport.setAppealContent(appealContent);
            newReport.setAppealImage(appealImage);
            newReport.setCreateTime(new Date());
            reportRepository.save(newReport);
            return Map.of("success", true, "message", "申诉材料已成功提交！");
        }

        return Map.of("success", false, "message", "商品已不存在，无法申诉");
    }
}