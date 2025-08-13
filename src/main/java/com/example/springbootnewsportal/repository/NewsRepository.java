package com.example.springbootnewsportal.repository;

import com.example.springbootnewsportal.model.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NewsRepository extends JpaRepository<News, Long>, JpaSpecificationExecutor<News> {
    Page<News> findAllByCategoryId(Long categoryId, Pageable pageable);

    Page<News> findAllByAuthorId(Long authorId, Pageable pageable);
}
