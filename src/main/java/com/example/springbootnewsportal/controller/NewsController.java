package com.example.springbootnewsportal.controller;

import com.example.springbootnewsportal.dto.NewsDetailsDto;
import com.example.springbootnewsportal.dto.NewsDto;
import com.example.springbootnewsportal.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {
    private final NewsService newsService;

    @PostMapping
    public ResponseEntity<NewsDetailsDto> createNews(
            @Valid @RequestBody NewsDto newsDto,
            @RequestHeader("X-User-Id") Long authorId) {

        NewsDetailsDto createdNews = newsService.createNews(newsDto, authorId);

        return ResponseEntity.created(URI.create("/api/news/" + createdNews.getId()))
                .body(createdNews);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NewsDetailsDto> getNews(@PathVariable Long id) {
        return ResponseEntity.ok(newsService.getNewsById(id));
    }

    @GetMapping
    public ResponseEntity<Page<NewsDto>> getAllNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String title) {
        return ResponseEntity.ok(newsService.getAllNews(
                PageRequest.of(page, size), categoryId, authorId, title));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NewsDto> updateNews(
            @PathVariable Long id,
            @Valid @RequestBody NewsDto newsDto,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(newsService.updateNews(id, newsDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNews(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        newsService.deleteNews(id);
        return ResponseEntity.noContent().build();
    }
}
