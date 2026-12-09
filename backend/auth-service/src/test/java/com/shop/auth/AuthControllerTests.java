package com.shop.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:auth_controller_test;MODE=MySQL")
class AuthControllerTests {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void seededAdminCanSignInAndReceivesAdminJwt() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@example.test\",\"password\":\"test-password-123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
            .andExpect(jsonPath("$.data.user.role").value("ADMIN"));
    }

    @Test
    void registrationAndRefreshRotateRefreshToken() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@example.test";
        MvcResult registered = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RegisterPayload(email, "secret-123", "Test User"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.user.role").value("CUSTOMER"))
            .andReturn();
        String original = objectMapper.readTree(registered.getResponse().getContentAsString())
            .path("data").path("refreshToken").asText();
        MvcResult refreshed = mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RefreshPayload(original))))
            .andExpect(status().isOk())
            .andReturn();
        String rotated = objectMapper.readTree(refreshed.getResponse().getContentAsString())
            .path("data").path("refreshToken").asText();
        org.assertj.core.api.Assertions.assertThat(rotated).isNotEqualTo(original).isNotBlank();
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RefreshPayload(original))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error.code").value("TOKEN_INVALID"));
    }

    private record RegisterPayload(String email, String password, String fullName) { }
    private record RefreshPayload(String refreshToken) { }
}
