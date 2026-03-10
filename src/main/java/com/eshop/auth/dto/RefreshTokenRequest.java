package com.eshop.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for the POST /api/auth/refresh endpoint.
 *
 * <p>Carries a previously issued refresh token. The field is mandatory and
 * validated at the controller boundary via {@code @Valid}.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequest {

    /**
     * The refresh token previously issued at login.
     * Must be non-blank.
     */
    @NotBlank(message = "Refresh token must not be blank")
    private String refreshToken;
}
