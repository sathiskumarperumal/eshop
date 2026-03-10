package com.eshop.auth.service;

import com.eshop.auth.dto.LoginRequest;
import com.eshop.auth.dto.LoginResponse;
import com.eshop.auth.dto.RefreshTokenRequest;
import com.eshop.auth.dto.RefreshTokenResponse;
import com.eshop.auth.exception.InvalidCredentialsException;
import com.eshop.auth.exception.InvalidTokenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

/**
 * Service implementing authentication business logic.
 *
 * <p>Handles user login via Spring Security's {@link AuthenticationManager},
 * issues JWT access and refresh tokens, and validates refresh tokens to issue
 * renewed access tokens.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    /**
     * Authenticates a user with email and password and returns JWT tokens on success.
     *
     * <p>If the credentials are invalid, throws {@link InvalidCredentialsException}
     * rather than leaking Spring Security internals.</p>
     *
     * @param request the login request containing email and password
     * @return a {@link LoginResponse} with access token, refresh token, expiry, and token type
     * @throws InvalidCredentialsException if authentication fails for any reason
     */
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            log.warn("Login failed for email: {}", request.getEmail());
            throw new InvalidCredentialsException();
        } catch (Exception ex) {
            log.warn("Authentication error for email: {}", request.getEmail());
            throw new InvalidCredentialsException();
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        log.info("Login successful for email: {}", request.getEmail());
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getAccessTokenExpirySeconds())
                .tokenType("Bearer")
                .build();
    }

    /**
     * Validates a refresh token and issues a new access token.
     *
     * @param request the refresh request containing the existing refresh token
     * @return a {@link RefreshTokenResponse} with a new access token and expiry
     * @throws InvalidTokenException if the refresh token is expired or malformed
     */
    public RefreshTokenResponse refresh(RefreshTokenRequest request) {
        log.info("Token refresh requested");
        String username = jwtService.extractUsername(request.getRefreshToken());
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!jwtService.isTokenValid(request.getRefreshToken(), userDetails)) {
            log.warn("Refresh token is invalid for user: {}", username);
            throw new InvalidTokenException("Refresh token is expired or invalid");
        }

        String newAccessToken = jwtService.generateAccessToken(userDetails);
        log.info("Token refreshed successfully for user: {}", username);

        return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .expiresIn(jwtService.getAccessTokenExpirySeconds())
                .build();
    }
}
