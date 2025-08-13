package com.example.springbootnewsportal.specification;

import com.example.springbootnewsportal.model.News;
import org.springframework.data.jpa.domain.Specification;

public class NewsSpecifications {
    public static Specification<News> hasCategory(Long categoryId) {
        return (root, query, criteriaBuilder) ->
                categoryId == null ? null : criteriaBuilder.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<News> hasAuthor(Long authorId) {
        return (root, query, criteriaBuilder) ->
                authorId == null ? null : criteriaBuilder.equal(root.get("author").get("id"), authorId);
    }

    public static Specification<News> titleContains(String title) {
        return (root, query, criteriaBuilder) ->
                title == null ? null : criteriaBuilder.like(root.get("title"), "%" + title + "%");
    }
}
