package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.UserDto;
import com.example.springbootnewsportal.exception.ResourceNotFoundException;
import com.example.springbootnewsportal.mapper.UserMapperImpl;
import com.example.springbootnewsportal.model.User;
import com.example.springbootnewsportal.repository.UserRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({UserMapperImpl.class, UserService.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Sql("/sql/insert_users.sql")
    void getUserById_ShouldReturnUser_WhenUserExists() {
        UserDto result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void getUserById_ShouldThrowException_WhenUserNotExists() {
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(999L));
    }

    @Test
    void createUser_ShouldSaveUserToDatabase() {
        UserDto userDto = new UserDto();
        userDto.setEmail("new@example.com");
        userDto.setUsername("John");

        UserDto result = userService.createUser(userDto);

        assertNotNull(result.getId());
        assertEquals("new@example.com", result.getEmail());

        User savedUser = userRepository.findById(result.getId()).orElseThrow();
        assertEquals("John", savedUser.getUsername());
    }

    @Test
    @Sql("/sql/insert_users.sql")
    void getAllUsers_ShouldReturnPageOfUsers() {
        Pageable pageable = PageRequest.of(0, 2);

        Page<UserDto> result = userService.getAllUsers(pageable);

        assertEquals(3, result.getTotalElements()); // assuming we have 3 users in insert_users.sql
        assertEquals(2, result.getContent().size());
    }

    @Test
    @Sql("/sql/insert_users.sql")
    void deleteUser_ShouldRemoveUserFromDatabase() {
        Long userId = 1L;
        assertTrue(userRepository.findById(userId).isPresent());

        userService.deleteUser(userId);

        assertFalse(userRepository.findById(userId).isPresent());
    }

    @Test
    @Sql("/sql/insert_users.sql")
    void createUser_ShouldHandleUniqueEmailConstraint() {
        UserDto userDto = new UserDto();
        userDto.setEmail("test@example.com"); // already exists in DB

        assertThrows(ConstraintViolationException.class, () -> userService.createUser(userDto));
    }
}
