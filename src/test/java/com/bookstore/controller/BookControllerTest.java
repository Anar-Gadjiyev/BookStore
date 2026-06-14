package com.bookstore.controller;

import com.bookstore.async.BookNotificationService;
import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private BookNotificationService notificationService;

    @Test
    @DisplayName("GET / shows index page with books (authenticated user)")
    @WithMockUser(username = "user", roles = "USER")
    void home_returnsIndexView() throws Exception {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Effective Java");
        book.setPrice(39.99);

        when(bookService.getAll()).thenReturn(List.of(book));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("books"));
    }

    @Test
    @DisplayName("GET /add is accessible for ADMIN")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void addBook_returnsAddView_forAdmin() throws Exception {
        mockMvc.perform(get("/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("add-book"));
    }

    @Test
    @DisplayName("GET /add returns 403 for USER role")
    @WithMockUser(username = "user", roles = "USER")
    void addBook_forbiddenForUser() throws Exception {
        mockMvc.perform(get("/add"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /save saves book and redirects (ADMIN)")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void save_redirectsHome_onSuccess() throws Exception {
        mockMvc.perform(post("/save")
                        .with(csrf())
                        .param("title", "Spring in Action")
                        .param("price", "34.99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(bookService, times(1)).save(any(Book.class));
    }

    @Test
    @DisplayName("POST /save shows form again when title is blank (ADMIN)")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void save_returnsForm_whenTitleBlank() throws Exception {
        mockMvc.perform(post("/save")
                        .with(csrf())
                        .param("title", "")
                        .param("price", "10.0"))
                .andExpect(status().isOk())
                .andExpect(view().name("add-book"));

        verify(bookService, never()).save(any());
    }
}
