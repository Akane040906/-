package com.example.gpspringboot.repository;

import com.example.gpspringboot.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByBookIdOrderByCreateTimeDesc(Long bookId);

    // 根据用户ID找到他发过的所有评论，用于修改资料时同步更新头像
    List<Comment> findByUserId(Long userId);

    // 【新增】：根据父评论ID找到所有的子回复，用于级联删除！
    List<Comment> findByParentId(Long parentId);
}