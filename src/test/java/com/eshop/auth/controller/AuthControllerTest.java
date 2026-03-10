package com.eshop.auth.controller;

import com.eshop.auth.dto.LoginRequest;
import com.eshop.auth.dto.LoginResponse;
import com.eshop.auth.dto.RefreshTokenRequest;
import com.eshop.auth.dto.RefreshTokenResponse;
import com.eshop.auth.exception.InvalidCredentialsException;
import com.eshop.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration-style unit tests for {@link AuthController} using {@link MockMvc}.
 *
 * <p>Exercises the HTTP contract layer including request validation, response
 * envelope structure, and HTTP status codes for AC-1, AC-2, and AC-5.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String LOGIN_URL = "/api/auth/login";
    private static final String REFRESH_URL = "/api/auth/refresh";

    // --- POST /api/auth/login ---

    @Test
    @DisplayName("AC-1: POST /api/auth/login with valid credentials returns 200 with accessToken and refreshToken")
    void should_return200WithTokens_when_loginWithValidCredentials() throws Exception {
        // given
        LoginRequest request = new LoginRequest("user@eshop.com", "User@1234");
        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken("mock.access.token")
                .refreshToken("mock.refresh.token")
                .expiresIn(1800L)
                .tokenType("Bearer")
                .build();
        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        // when / then
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("mock.access.token"))
                .andExpect(jsonPath("$.data.refreshToken").value("mock.refresh.token"))
                .andExpect(jsonPath("$.data.expiresIn").value(1800))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    @Test
    @DisplayName("AC-2: POST /api/auth/login with wrong credentials returns 401 with success:false")
    void should_return401_when_loginWithInvalidCredentials() throws Exception {
        // given
        LoginRequest request = new LoginRequest("user@eshop.com", "wrongPassword");
        when(authService.login(any(LoginRequest.class))).thenThrow(new InvalidCredentialsException());

        // when / then
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    @DisplayName("AC-2: POST /api/auth/login with blank email returns 400 validation error")
    void should_return400_when_loginWithBlankEmail() throws Exception {
        // given
        LoginRequest request = new LoginRequest("", "User@1234");

        // when / then
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("AC-2: POST /api/auth/login with blank password returns 400 validation error")
    void should_return400_when_loginWithBlankPassword() throws Exception {
        // given
        LoginRequest request = new LoginRequest("user@eshop.com", "");

        // when / then
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("AC-3: Protected endpoints return 401 when called without Authorization header")
    void should_return401_when_protectedEndpointAccessedWithoutToken() throws Exception {
        // when / then — /api/secure is not an auth endpoint; no JWT means 401
        mockMvc.perform(post("/api/secure/anything")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    // --- POST /api/auth/refresh ---

    @Test
    @DisplayName("AC-5: POST /api/auth/refresh with valid refresh token returns 200 with new accessToken")
    void should_return200WithNewAccessToken_when_refreshTokenIsValid() throws Exception {
        // given
        RefreshTokenRequest request = new RefreshTokenRequest("mock.refresh.token");
        RefreshTokenResponse refreshResponse = RefreshTokenResponse.builder()
                .accessToken("new.access.token")
                .expiresIn(1800L)
                .build();
        when(authService.refresh(any(RefreshTokenRequest.class))).thenReturn(refreshResponse);

        // when / then
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("new.access.token"))
                .andExpect(jsonPath("$.data.expiresIn").value(1800));
    }

    @Test
    @DisplayName("AC-5: POST /api/auth/refresh with blank refresh token returns 400 validation error")
    void should_return400_when_refreshTokenIsBlank() throws Exception {
        // given
        RefreshTokenRequest request = new RefreshTokenRequest("");

        // when / then
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
