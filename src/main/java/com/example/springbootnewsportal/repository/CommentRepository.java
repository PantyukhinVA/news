package com.example.springbootnewsportal.repository;

import com.example.springbootnewsportal.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findAllByNewsId(Long newsId);
}
