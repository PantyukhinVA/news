package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.CategoryDto;
import com.example.springbootnewsportal.model.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface CategoryMapper {
    CategoryDto toDto(Category category);

    Category toEntity(CategoryDto categoryDto);
}
