package com.example.springbootnewsportal.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NewsDto {
    private Long id;
    private String title;
    private String content;
    private CategoryDto category;
    private UserDto author;
    private LocalDateTime createdAt;
    private Integer commentCount;
}
