package com.example.springbootnewsportal.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class NewsDetailsDto {
    private Long id;
    private String title;
    private String content;
    private CategoryDto category;
    private UserDto author;
    private LocalDateTime createdAt;
    private List<CommentDto> comments;
}
