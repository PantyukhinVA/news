package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.CommentDto;
import com.example.springbootnewsportal.model.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface CommentMapper {

    @Mapping(target = "news", ignore = true) // Игнорируем при преобразовании из DTO
    Comment toEntity(CommentDto commentDto);

    @Mapping(source = "news.id", target = "newsId") // Добавляем newsId в DTO
    CommentDto toDto(Comment comment);

    default Comment fromId(Long id) {
        if (id == null) {
            return null;
        }
        Comment comment = new Comment();
        comment.setId(id);
        return comment;
    }
}
