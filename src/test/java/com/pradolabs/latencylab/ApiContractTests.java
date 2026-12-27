package com.pradolabs.latencylab;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiContractTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM users");
        insertUser("alice", "alice@example.com", "Alice bio", "https://example.com/alice.png");
        insertUser("bob", "bob@example.com", "Bob bio", null);
        insertUser("carol", "carol@example.com", null, null);
    }

    @Test
    void fullBenchmarkReturnsPagedEnvelopeOrderedById() throws Exception {
        mockMvc.perform(get("/api/v1/benchmarks/users/full")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].username").value("alice"))
                .andExpect(jsonPath("$.data[0].email").value("alice@example.com"))
                .andExpect(jsonPath("$.data[0].bio").doesNotExist())
                .andExpect(jsonPath("$.data[1].username").value("bob"))
                .andExpect(jsonPath("$.meta.page").value(0))
                .andExpect(jsonPath("$.meta.size").value(2))
                .andExpect(jsonPath("$.meta.total").value(3))
                .andExpect(jsonPath("$.meta.totalPages").value(2))
                .andExpect(jsonPath("$.links.self").value("/api/v1/benchmarks/users/full?page=0&size=2"))
                .andExpect(jsonPath("$.links.next").value("/api/v1/benchmarks/users/full?page=1&size=2"))
                .andExpect(jsonPath("$.links.previous").doesNotExist())
                .andExpect(header().exists("X-Request-Id"));
    }

    @Test
    void fullBenchmarkSupportsNextAndPreviousLinks() throws Exception {
        mockMvc.perform(get("/api/v1/benchmarks/users/full")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].username").value("carol"))
                .andExpect(jsonPath("$.links.previous").value("/api/v1/benchmarks/users/full?page=0&size=2"))
                .andExpect(jsonPath("$.links.next").doesNotExist());
    }

    @Test
    void summaryBenchmarkReturnsTheSameUserContractAsFull() throws Exception {
        mockMvc.perform(get("/api/v1/benchmarks/users/summary")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].username").value("alice"))
                .andExpect(jsonPath("$.data[0].email").value("alice@example.com"))
                .andExpect(jsonPath("$.data[0].bio").doesNotExist())
                .andExpect(jsonPath("$.meta.page").value(0))
                .andExpect(jsonPath("$.meta.size").value(20))
                .andExpect(jsonPath("$.meta.total").value(3))
                .andExpect(jsonPath("$.meta.totalPages").value(1))
                .andExpect(jsonPath("$.links.self").value("/api/v1/benchmarks/users/summary?page=0&size=20"));
    }

    @Test
    void invalidPageSizeReturnsValidationProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/benchmarks/users/full")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.instance").value("/api/v1/benchmarks/users/full"))
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andExpect(jsonPath("$.details", hasSize(1)))
                .andExpect(jsonPath("$.details[0].field").value("size"))
                .andExpect(jsonPath("$.details[0].message").isNotEmpty())
                .andExpect(header().exists("X-Request-Id"));
    }

    @Test
    void nonNumericPageReturnsInvalidParameterProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/benchmarks/users/summary")
                        .param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("invalid_parameter"))
                .andExpect(jsonPath("$.details[0].field").value("page"));
    }

    @Test
    void createUserReturnsCreatedProfileAndPersistsUser() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "dave",
                                  "email": "dave@example.com",
                                  "bio": "Dave bio",
                                  "profilePictureUrl": "https://example.com/dave.png"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string("Location", matchesPattern("/api/v1/users/\\d+/profile")))
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("dave"))
                .andExpect(jsonPath("$.email").value("dave@example.com"))
                .andExpect(jsonPath("$.bio").value("Dave bio"))
                .andExpect(jsonPath("$.profilePictureUrl").value("https://example.com/dave.png"));

        Long createdId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE username = ?", Long.class, "dave");

        mockMvc.perform(get("/api/v1/users/{id}/profile", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.username").value("dave"));
    }

    @Test
    void createUserWithInvalidPayloadReturnsValidationProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": " ",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users"))
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andExpect(jsonPath("$.details", hasSize(2)))
                .andExpect(jsonPath("$.details[*].field", containsInAnyOrder("username", "email")));
    }

    @Test
    void profileReturnsUserProfile() throws Exception {
        Long aliceId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE username = ?", Long.class, "alice");

        mockMvc.perform(get("/api/v1/users/{id}/profile", aliceId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(aliceId))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.bio").value("Alice bio"))
                .andExpect(jsonPath("$.profilePictureUrl").value("https://example.com/alice.png"));
    }

    @Test
    void missingProfileReturnsNotFoundProblemDetailAndPropagatesRequestId() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}/profile", 999999L)
                        .header("X-Request-Id", "req-test-123"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("user_not_found"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/999999/profile"))
                .andExpect(jsonPath("$.requestId").value("req-test-123"))
                .andExpect(header().string("X-Request-Id", "req-test-123"));
    }

    @Test
    void nonNumericProfileIdReturnsInvalidParameterProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/users/abc/profile"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("invalid_parameter"))
                .andExpect(jsonPath("$.details[0].field").value("id"));
    }

    @Test
    void unknownRouteReturnsNotFoundProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("not_found"))
                .andExpect(jsonPath("$.requestId").isNotEmpty());
    }

    @Test
    void openApiDescriptionIsExposed() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.info.title").value("LatencyLab API"));
    }

    private void insertUser(String username, String email, String bio, String profilePictureUrl) {
        jdbcTemplate.update(
                "INSERT INTO users (username, email, bio, profile_picture_url, create_at) VALUES (?, ?, ?, ?, ?)",
                username,
                email,
                bio,
                profilePictureUrl,
                Timestamp.valueOf(LocalDateTime.of(2026, 1, 1, 12, 0)));
    }
}
