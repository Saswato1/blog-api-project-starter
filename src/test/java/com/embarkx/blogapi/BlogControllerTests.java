package com.embarkx.blogapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BlogController.class)
public class BlogControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        // Clear the posts list before each test
        BlogController controller = new BlogController();
        controller.getAllPosts().clear();
    }

    @Test
    public void testCreatePost() throws Exception {
        mockMvc.perform(post("/api/posts")
                .param("title", "Test Title")
                .param("content", "Test Content"))
                .andExpect(status().isCreated())
                .andExpect(content().string("Post created"));
    }

    @Test
    public void testCreatePost_WithEmptyTitle() throws Exception {
        mockMvc.perform(post("/api/posts")
                .param("title", "")
                .param("content", "Test Content"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Title cannot be empty"));
    }

    @Test
    public void testGetAllPosts() throws Exception {
        mockMvc.perform(post("/api/posts")
                .param("title", "Test Title")
                .param("content", "Test Content"));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Test Title:Test Content"));
    }

    @Test
    public void testGetPost() throws Exception {
        mockMvc.perform(post("/api/posts")
                .param("title", "Test Title")
                .param("content", "Test Content"));

        mockMvc.perform(get("/api/posts/0"))
                .andExpect(status().isOk())
                .andExpect(content().string("Test Title:Test Content"));
    }

    @Test
    public void testValidateContent_OK() throws Exception {
        mockMvc.perform(post("/api/posts/validate")
                .param("content", "This is a valid content."))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    public void testValidateContent_TooLong() throws Exception {
        String longContent = "a".repeat(5001);
        mockMvc.perform(post("/api/posts/validate")
                .param("content", longContent))
                .andExpect(status().isOk())
                .andExpect(content().string("Too long"));
    }

    @Test
    public void testDeletePost() throws Exception {
        mockMvc.perform(post("/api/posts")
                .param("title", "Test Title")
                .param("content", "Test Content"));

        mockMvc.perform(delete("/api/posts/0"))
                .andExpect(status().isOk())
                .andExpect(content().string("Deleted"));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    public void testGetTotalWordCount() throws Exception {
        mockMvc.perform(get("/api/posts/total"))
                .andExpect(status().isOk())
                .andExpect(content().string("Total words: 100200300"));
    }
}