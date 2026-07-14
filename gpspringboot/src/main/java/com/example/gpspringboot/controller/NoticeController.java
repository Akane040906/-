package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Notice;
import com.example.gpspringboot.repository.NoticeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    @Autowired private NoticeRepository noticeRepository;

    @GetMapping("/list")
    public List<Notice> getAll() {
        List<Notice> list = noticeRepository.findAll();
        list.sort((n1, n2) -> {
            if (n1.getCreateTime() != null && n2.getCreateTime() != null) {
                return n2.getCreateTime().compareTo(n1.getCreateTime());
            }
            return 0;
        });
        return list;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Notice notice) {
        if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
            return Map.of("success", false, "message", "公告内容不能为空");
        }
        if (notice.getCreateTime() == null) {
            notice.setCreateTime(new Date());
        }
        if (notice.getExpireTime() == null) {
            notice.setExpireTime(new Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000));
        }
        try {
            noticeRepository.save(notice);
            return Map.of("success", true, "message", "全站公告发布成功！");
        } catch (Exception e) {
            return Map.of("success", false, "message", "发布失败：数据库保存异常");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        noticeRepository.deleteById(id);
        return Map.of("success", true, "message", "公告已成功撤销");
    }
}