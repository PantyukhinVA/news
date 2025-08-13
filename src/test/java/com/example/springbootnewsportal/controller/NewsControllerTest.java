package com.example.springbootnewsportal.controller;

import com.example.springbootnewsportal.dto.CategoryDto;
import com.example.springbootnewsportal.dto.NewsDetailsDto;
import com.example.springbootnewsportal.dto.NewsDto;
import com.example.springbootnewsportal.service.NewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NewsController.class)
@AutoConfigureMockMvc(addFilters = false)
class NewsControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NewsService newsService;

    @Test
    void getNews_ShouldReturnNewsDetails() throws Exception {
        // Arrange
        NewsDetailsDto dto = new NewsDetailsDto();
        dto.setId(1L);
        when(newsService.getNewsById(1L)).thenReturn(dto);

        // Act & Assert
        mockMvc.perform(get("/api/news/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void createNews_ShouldReturnCreated() throws Exception {
        // Подготовка данных
        NewsDto requestDto = new NewsDto();
        requestDto.setTitle("Test News");
        requestDto.setContent("Test Content");

        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setId(1L);
        requestDto.setCategory(categoryDto);

        NewsDetailsDto responseDto = new NewsDetailsDto();
        responseDto.setId(1L);
        responseDto.setTitle("Test News");

        when(newsService.createNews(any(NewsDto.class), eq(1L))).thenReturn(responseDto);


        mockMvc.perform(post("/api/news")
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(header().string("Location", containsString("/api/news/1")))
                .andExpect(jsonPath("$.title").value("Test News"));
    }
}
