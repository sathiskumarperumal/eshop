package com.eshop.auth.config;

import com.eshop.auth.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for {@link SecurityConfig}.
 *
 * <p>Verifies that:
 * <ul>
 *   <li>All security beans ({@link PasswordEncoder}, {@link AuthenticationProvider},
 *       {@link AuthenticationManager}, {@link SecurityFilterChain}) are present in the
 *       Spring application context.</li>
 *   <li>The {@code /api/auth/**} endpoints are publicly accessible (no JWT required).</li>
 *   <li>All other endpoints require authentication and return HTTP 401 when accessed
 *       without a Bearer token.</li>
 *   <li>The {@link PasswordEncoder} correctly encodes and verifies passwords using BCrypt.</li>
 * </ul>
 * </p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationProvider authenticationProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @MockBean
    private com.eshop.auth.service.AuthService authService;

    // ---------------------------------------------------------------
    // Bean presence checks
    // ---------------------------------------------------------------

    @Test
    @DisplayName("PasswordEncoder bean is present in context and is BCrypt")
    void should_havePasswordEncoderBean_when_contextLoads() {
        assertThat(passwordEncoder).isNotNull();
        assertThat(passwordEncoder.getClass().getSimpleName()).isEqualTo("BCryptPasswordEncoder");
    }

    @Test
    @DisplayName("AuthenticationProvider bean is present in context")
    void should_haveAuthenticationProviderBean_when_contextLoads() {
        assertThat(authenticationProvider).isNotNull();
    }

    @Test
    @DisplayName("AuthenticationManager bean is present in context")
    void should_haveAuthenticationManagerBean_when_contextLoads() {
        assertThat(authenticationManager).isNotNull();
    }

    @Test
    @DisplayName("SecurityFilterChain bean is present in context")
    void should_haveSecurityFilterChainBean_when_contextLoads() {
        assertThat(securityFilterChain).isNotNull();
    }

    // ---------------------------------------------------------------
    // PasswordEncoder functional tests
    // ---------------------------------------------------------------

    @Test
    @DisplayName("PasswordEncoder encodes a plain-text password to a non-blank BCrypt hash")
    void should_encodePlainTextPassword_when_encodeIsCalled() {
        // given
        String plainText = "Admin@1234";

        // when
        String encoded = passwordEncoder.encode(plainText);

        // then
        assertThat(encoded).isNotBlank();
        assertThat(encoded).startsWith("$2a$");
        assertThat(encoded).isNotEqualTo(plainText);
    }

    @Test
    @DisplayName("PasswordEncoder matches a plain-text password against its BCrypt hash")
    void should_matchEncodedPassword_when_matchesIsCalled() {
        // given
        String plainText = "User@1234";
        String encoded = passwordEncoder.encode(plainText);

        // when
        boolean matches = passwordEncoder.matches(plainText, encoded);

        // then
        assertThat(matches).isTrue();
    }

    @Test
    @DisplayName("PasswordEncoder rejects a wrong password against a BCrypt hash")
    void should_rejectWrongPassword_when_matchesIsCalledWithWrongValue() {
        // given
        String plainText = "User@1234";
        String encoded = passwordEncoder.encode(plainText);

        // when
        boolean matches = passwordEncoder.matches("WrongPassword", encoded);

        // then
        assertThat(matches).isFalse();
    }

    // ---------------------------------------------------------------
    // Security filter chain: public vs protected endpoints
    // ---------------------------------------------------------------

    @Test
    @DisplayName("POST /api/auth/login is publicly accessible — no 401 for missing token")
    void should_allowPublicAccess_when_requestIsToAuthLoginEndpoint() throws Exception {
        // when / then — even without a JWT, the auth endpoint should not return 401 (Spring
        // Security will pass it through to the controller, which may return 400 for empty body)
        mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(401));
    }

    @Test
    @DisplayName("POST /api/auth/refresh is publicly accessible — no 401 for missing token")
    void should_allowPublicAccess_when_requestIsToAuthRefreshEndpoint() throws Exception {
        // when / then
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(401));
    }

    @Test
    @DisplayName("GET /api/secure/resource returns 401 when no Authorization header is present")
    void should_return401_when_protectedEndpointAccessedWithoutJwt() throws Exception {
        // when / then
        mockMvc.perform(get("/api/secure/resource"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/users returns 401 when no Authorization header is present")
    void should_return401_when_usersEndpointAccessedWithoutJwt() throws Exception {
        // when / then
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }
}
