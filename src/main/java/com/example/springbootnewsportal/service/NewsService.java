package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.NewsDetailsDto;
import com.example.springbootnewsportal.dto.NewsDto;
import com.example.springbootnewsportal.exception.ResourceNotFoundException;
import com.example.springbootnewsportal.mapper.NewsMapper;
import com.example.springbootnewsportal.model.Category;
import com.example.springbootnewsportal.model.News;
import com.example.springbootnewsportal.model.User;
import com.example.springbootnewsportal.repository.CategoryRepository;
import com.example.springbootnewsportal.repository.NewsRepository;
import com.example.springbootnewsportal.repository.UserRepository;
import com.example.springbootnewsportal.security.aop.annotation.CheckOwnership;
import com.example.springbootnewsportal.specification.NewsSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NewsService {
    private final NewsRepository newsRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final NewsMapper newsMapper;

    public NewsDetailsDto createNews(NewsDto newsDto, Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = categoryRepository.findById(newsDto.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        News news = newsMapper.toEntity(newsDto);
        news.setAuthor(author);
        news.setCategory(category);

        news = newsRepository.save(news);
        return newsMapper.toDetailsDto(news);
    }

    public NewsDetailsDto getNewsById(Long id) {
        return newsRepository.findById(id)
                .map(newsMapper::toDetailsDto)
                .orElseThrow(() -> new ResourceNotFoundException("News not found"));
    }

    public Page<NewsDto> getAllNews(Pageable pageable, Long categoryId, Long authorId, String title) {
        Specification<News> spec = Specification.where(NewsSpecifications.hasCategory(categoryId))
                .and(NewsSpecifications.hasAuthor(authorId))
                .and(NewsSpecifications.titleContains(title));

        return newsRepository.findAll(spec, pageable)
                .map(newsMapper::toDto);
    }

    @CheckOwnership(entityType = CheckOwnership.EntityType.NEWS)
    public NewsDto updateNews(Long id, NewsDto newsDto) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("News not found"));

        news.setTitle(newsDto.getTitle());
        news.setContent(newsDto.getContent());

        if (newsDto.getCategory() != null && newsDto.getCategory().getId() != null) {
            Category category = categoryRepository.findById(newsDto.getCategory().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            news.setCategory(category);
        }

        news = newsRepository.save(news);
        return newsMapper.toDto(news);
    }

    @CheckOwnership(entityType = CheckOwnership.EntityType.NEWS)
    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }
}
