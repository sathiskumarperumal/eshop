package com.eshop.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for the POST /api/auth/login endpoint.
 *
 * <p>Carries user credentials. Both fields are mandatory and the email must
 * be a well-formed address. Validated at the controller boundary via {@code @Valid}.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * The user's registered email address.
     * Must be non-blank and in valid email format.
     */
    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email must be a valid address")
    private String email;

    /**
     * The user's plain-text password.
     * Must be non-blank; never logged or exposed in responses.
     */
    @NotBlank(message = "Password must not be blank")
    private String password;
}
