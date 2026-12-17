package com.example.studentapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private Map<String, Object> body(String email) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("firstName", "Asha");
        m.put("lastName", "Kumar");
        m.put("email", email);
        m.put("dateOfBirth", "2004-05-17");
        m.put("course", "Computer Science");
        m.put("gpa", 3.75);
        return m;
    }

    private long createStudent(String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body(email))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode n = json.readTree(r.getResponse().getContentAsString());
        return n.get("id").asLong();
    }

    @Test
    @DisplayName("POST creates a student -> 201 + Location header")
    void create() throws Exception {
        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body("Create@Example.com"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("create@example.com"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("POST with invalid data -> 400 with field errors")
    void createInvalid() throws Exception {
        Map<String, Object> bad = body("not-an-email");
        bad.put("firstName", "");
        bad.put("dateOfBirth", "2999-01-01");
        bad.put("gpa", 5.5);
        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(4)))
                .andExpect(jsonPath("$.fieldErrors[*].field",
                        containsInAnyOrder("firstName", "email", "dateOfBirth", "gpa")));
    }

    @Test
    @DisplayName("POST malformed JSON -> 400")
    void malformedJson() throws Exception {
        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST duplicate email -> 409")
    void duplicateEmail() throws Exception {
        createStudent("dup@example.com");
        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body("dup@example.com"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @DisplayName("GET by id -> 200, unknown id -> 404")
    void getById() throws Exception {
        long id = createStudent("get@example.com");
        mvc.perform(get("/api/v1/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Asha"));
        mvc.perform(get("/api/v1/students/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with id 999999 was not found"));
    }

    @Test
    @DisplayName("GET list supports paging and course filter, rejects bad paging")
    void list() throws Exception {
        createStudent("l1@example.com");
        createStudent("l2@example.com");
        mvc.perform(get("/api/v1/students").param("course", "computer science").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(2)));
        mvc.perform(get("/api/v1/students").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("size"));
        mvc.perform(get("/api/v1/students").param("page", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT replaces all fields; requires full body")
    void put() throws Exception {
        long id = createStudent("put@example.com");
        Map<String, Object> updated = body("put@example.com");
        updated.put("course", "Mathematics");
        updated.put("gpa", 3.1);
        mvc.perform(put("/api/v1/students/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("Mathematics"))
                .andExpect(jsonPath("$.gpa").value(3.1));
        mvc.perform(put("/api/v1/students/{id}", id).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/students/{id}", 424242).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(updated)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH changes only supplied fields and validates them")
    void patch() throws Exception {
        long id = createStudent("patch@example.com");
        mvc.perform(patch("/api/v1/students/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"course\":\"Data Science\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("Data Science"))
                .andExpect(jsonPath("$.firstName").value("Asha"))
                .andExpect(jsonPath("$.email").value("patch@example.com"));
        mvc.perform(patch("/api/v1/students/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nope\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"));
    }

    @Test
    @DisplayName("PATCH to another student's email -> 409")
    void patchDuplicate() throws Exception {
        createStudent("a@example.com");
        long b = createStudent("b@example.com");
        mvc.perform(patch("/api/v1/students/{id}", b).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@example.com\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("DELETE -> 204, then GET -> 404, second DELETE -> 404")
    void delete() throws Exception {
        long id = createStudent("del@example.com");
        mvc.perform(delete("/api/v1/students/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/students/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/students/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("OpenAPI document is published")
    void openApi() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Student Records API"))
                .andExpect(jsonPath("$.paths['/api/v1/students/{id}'].patch").exists());
    }
}
