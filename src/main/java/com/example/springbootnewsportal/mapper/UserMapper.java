package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.UserDto;
import com.example.springbootnewsportal.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(UserDto userDto);

    UserDto toDto(User user);
}
