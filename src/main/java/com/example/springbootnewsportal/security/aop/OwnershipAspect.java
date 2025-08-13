package com.example.springbootnewsportal.security.aop;

import com.example.springbootnewsportal.exception.ForbiddenException;
import com.example.springbootnewsportal.exception.ResourceNotFoundException;
import com.example.springbootnewsportal.exception.UnauthorizedException;
import com.example.springbootnewsportal.model.Comment;
import com.example.springbootnewsportal.model.News;
import com.example.springbootnewsportal.repository.CommentRepository;
import com.example.springbootnewsportal.repository.NewsRepository;
import com.example.springbootnewsportal.security.aop.annotation.CheckOwnership;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

@Aspect
@Component
@RequiredArgsConstructor
public class OwnershipAspect {
    private final NewsRepository newsRepository;
    private final CommentRepository commentRepository;

    @Before("@annotation(checkOwnership)")
    public void checkOwnership(JoinPoint joinPoint, CheckOwnership checkOwnership) {
        // 1. Получение текущего пользователя
        HttpServletRequest request = ((ServletRequestAttributes)
                Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();

        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null) {
            throw new UnauthorizedException("User ID is required");
        }

        Long currentUserId = Long.parseLong(userIdHeader);

        // 2. Получение ID сущности из аргументов метода
        Long entityId = (Long) joinPoint.getArgs()[0];

        // 3. Проверка прав в зависимости от типа сущности
        switch (checkOwnership.entityType()) {
            case NEWS:
                News news = newsRepository.findById(entityId)
                        .orElseThrow(() -> new ResourceNotFoundException("News not found"));
                if (!news.getAuthor().getId().equals(currentUserId)) {
                    throw new ForbiddenException("You are not the owner of this news");
                }
                break;

            case COMMENT:
                Comment comment = commentRepository.findById(entityId)
                        .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
                if (!comment.getAuthor().getId().equals(currentUserId)) {
                    throw new ForbiddenException("You are not the owner of this comment");
                }
                break;
        }
    }
}

