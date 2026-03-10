package com.eshop.auth.controller;

import com.eshop.auth.dto.ApiResponse;
import com.eshop.auth.dto.LoginRequest;
import com.eshop.auth.dto.LoginResponse;
import com.eshop.auth.dto.RefreshTokenRequest;
import com.eshop.auth.dto.RefreshTokenResponse;
import com.eshop.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing authentication endpoints for the Eshop platform.
 *
 * <p>Handles login and token refresh operations. All endpoints under
 * {@code /api/auth/**} are publicly accessible; JWT validation is not required.</p>
 */
@RestController
@RequestMapping("/api/auth")
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticates a user with email and password, returning JWT tokens on success.
     *
     * <p>Satisfies AC-1 and AC-2:
     * <ul>
     *   <li>Valid credentials → 200 with accessToken, refreshToken, expiresIn, tokenType</li>
     *   <li>Invalid credentials → 401 via {@link com.eshop.auth.exception.GlobalExceptionHandler}</li>
     * </ul>
     * </p>
     *
     * @param request the login request containing email and password; validated via {@code @Valid}
     * @return 200 OK with a {@link LoginResponse} wrapped in {@link ApiResponse}
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/auth/login — email={}", request.getEmail());
        LoginResponse loginResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(loginResponse));
    }

    /**
     * Issues a new access token using a valid refresh token.
     *
     * <p>Satisfies AC-5: POST /api/auth/refresh with valid refresh token returns new accessToken.</p>
     *
     * @param request the refresh request containing the existing refresh token; validated via {@code @Valid}
     * @return 200 OK with a {@link RefreshTokenResponse} wrapped in {@link ApiResponse}
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        log.info("POST /api/auth/refresh");
        RefreshTokenResponse refreshResponse = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.success(refreshResponse));
    }
}
