package com.example.books;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTests {

    private static final String BOOK = "{\"title\":\"Refactoring\",\"author\":\"Martin Fowler\"}";

    @Autowired
    MockMvc mvc;

    @Test
    void noCredentialsGives401Json() throws Exception {
        mvc.perform(get("/api/books"))
           .andExpect(status().isUnauthorized())
           .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void wrongPasswordGives401Json() throws Exception {
        mvc.perform(get("/api/books").with(httpBasic("user", "wrong")))
           .andExpect(status().isUnauthorized())
           .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void userCanReadBooks() throws Exception {
        mvc.perform(get("/api/books").with(httpBasic("user", "user123")))
           .andExpect(status().isOk());
    }

    @Test
    void userCannotCreateBook() throws Exception { // @PreAuthorize rule
        mvc.perform(post("/api/books").with(httpBasic("user", "user123"))
                   .contentType(MediaType.APPLICATION_JSON).content(BOOK))
           .andExpect(status().isForbidden())
           .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void userCannotListUsers() throws Exception { // URL rule
        mvc.perform(get("/api/admin/users").with(httpBasic("user", "user123")))
           .andExpect(status().isForbidden())
           .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminCanCreateBook() throws Exception {
        mvc.perform(post("/api/books").with(httpBasic("admin", "admin123"))
                   .contentType(MediaType.APPLICATION_JSON).content(BOOK))
           .andExpect(status().isCreated());
    }

    @Test
    void registeredUserCanLogIn() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                   .content("{\"username\":\"newuser\",\"password\":\"password123\"}"))
           .andExpect(status().isCreated());
        mvc.perform(get("/api/auth/me").with(httpBasic("newuser", "password123")))
           .andExpect(jsonPath("$.role").value("USER"));
    }
}
