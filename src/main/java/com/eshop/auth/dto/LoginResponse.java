package com.eshop.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO returned on successful login.
 *
 * <p>Contains the JWT access token, refresh token, token type, and the access
 * token expiry time in seconds.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * Short-lived JWT access token (30 minutes).
     */
    private String accessToken;

    /**
     * Long-lived refresh token (7 days) used to obtain new access tokens.
     */
    private String refreshToken;

    /**
     * Access token expiry duration in seconds. Default: 1800 (30 minutes).
     */
    private long expiresIn;

    /**
     * Token scheme to use in the Authorization header. Always {@code "Bearer"}.
     */
    private String tokenType;
}
