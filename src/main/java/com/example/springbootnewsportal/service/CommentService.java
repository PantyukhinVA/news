package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.CommentDto;
import com.example.springbootnewsportal.exception.ResourceNotFoundException;
import com.example.springbootnewsportal.mapper.CommentMapper;
import com.example.springbootnewsportal.model.Comment;
import com.example.springbootnewsportal.model.News;
import com.example.springbootnewsportal.model.User;
import com.example.springbootnewsportal.repository.CommentRepository;
import com.example.springbootnewsportal.repository.NewsRepository;
import com.example.springbootnewsportal.repository.UserRepository;
import com.example.springbootnewsportal.security.aop.annotation.CheckOwnership;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final NewsRepository newsRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public CommentDto createComment(CommentDto commentDto, Long newsId, Long authorId) {
        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new ResourceNotFoundException("News not found"));
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Comment comment = commentMapper.toEntity(commentDto);
        comment.setNews(news);
        comment.setAuthor(author);

        comment = commentRepository.save(comment);
        return commentMapper.toDto(comment);
    }

    public List<CommentDto> getCommentsByNewsId(Long newsId) {
        return commentRepository.findAllByNewsId(newsId).stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());
    }

    @CheckOwnership(entityType = CheckOwnership.EntityType.COMMENT)
    public CommentDto updateComment(Long id, CommentDto commentDto) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        comment.setContent(commentDto.getContent());
        comment = commentRepository.save(comment);
        return commentMapper.toDto(comment);
    }

    @CheckOwnership(entityType = CheckOwnership.EntityType.COMMENT)
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}
