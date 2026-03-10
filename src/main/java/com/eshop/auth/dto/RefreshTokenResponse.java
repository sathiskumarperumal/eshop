package com.eshop.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO returned on successful token refresh.
 *
 * <p>Contains a newly issued JWT access token and its expiry in seconds.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenResponse {

    /**
     * Newly issued short-lived JWT access token (30 minutes).
     */
    private String accessToken;

    /**
     * Access token expiry duration in seconds. Default: 1800 (30 minutes).
     */
    private long expiresIn;
}
