package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.CommentDto;
import com.example.springbootnewsportal.dto.NewsDetailsDto;
import com.example.springbootnewsportal.dto.NewsDto;
import com.example.springbootnewsportal.model.Comment;
import com.example.springbootnewsportal.model.News;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = {UserMapper.class, CategoryMapper.class, CommentMapper.class})
public interface NewsMapper {

    @Mapping(target = "commentCount", expression = "java(news.getComments().size())")
    NewsDto toDto(News news);

    @Mapping(target = "comments", qualifiedByName = "mapComments")
    NewsDetailsDto toDetailsDto(News news);

    @Mapping(target = "comments", ignore = true)
    News toEntity(NewsDto newsDto);

    @Named("mapComments")
    default List<CommentDto> mapComments(List<Comment> comments) {
        return comments.stream()
                .map(comment -> {
                    CommentDto dto = new CommentDto();
                    dto.setId(comment.getId());
                    dto.setContent(comment.getContent());
                    dto.setAuthor(new UserMapperImpl().toDto(comment.getAuthor()));
                    dto.setCreatedAt(comment.getCreatedAt());
                    dto.setNewsId(comment.getNews() != null ? comment.getNews().getId() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
