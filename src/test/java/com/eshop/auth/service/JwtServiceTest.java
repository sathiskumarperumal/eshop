package com.eshop.auth.service;

import com.eshop.auth.exception.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link JwtService}.
 *
 * <p>Covers AC-4 (expired/malformed token rejection) and token generation/validation
 * behaviour for access and refresh tokens.</p>
 */
@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private JwtService underTest;
    private UserDetails userDetails;

    private static final String TEST_SECRET =
            "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm";

    @BeforeEach
    void setUp() {
        underTest = new JwtService(TEST_SECRET, 1800L, 604800L);
        userDetails = User.builder()
                .username("user@eshop.com")
                .password("password")
                .authorities(Collections.emptyList())
                .build();
    }

    @Test
    @DisplayName("AC-1: generateAccessToken returns a non-blank signed JWT for a valid user")
    void should_returnNonBlankToken_when_generateAccessTokenCalledWithValidUser() {
        // given — userDetails set up in setUp()

        // when
        String token = underTest.generateAccessToken(userDetails);

        // then
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("AC-1: generateRefreshToken returns a non-blank signed JWT for a valid user")
    void should_returnNonBlankRefreshToken_when_generateRefreshTokenCalledWithValidUser() {
        // given — userDetails set up in setUp()

        // when
        String token = underTest.generateRefreshToken(userDetails);

        // then
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("AC-1: extractUsername returns the correct subject from an access token")
    void should_returnCorrectUsername_when_extractUsernameCalledOnValidToken() {
        // given
        String token = underTest.generateAccessToken(userDetails);

        // when
        String username = underTest.extractUsername(token);

        // then
        assertThat(username).isEqualTo("user@eshop.com");
    }

    @Test
    @DisplayName("AC-1: isTokenValid returns true for a fresh access token belonging to the correct user")
    void should_returnTrue_when_isTokenValidCalledWithMatchingUserAndFreshToken() {
        // given
        String token = underTest.generateAccessToken(userDetails);

        // when
        boolean valid = underTest.isTokenValid(token, userDetails);

        // then
        assertThat(valid).isTrue();
    }

    @Test
    @DisplayName("AC-4: isTokenValid returns false when token belongs to a different user")
    void should_returnFalse_when_isTokenValidCalledWithWrongUser() {
        // given
        String token = underTest.generateAccessToken(userDetails);
        UserDetails otherUser = User.builder()
                .username("admin@eshop.com")
                .password("password")
                .authorities(Collections.emptyList())
                .build();

        // when
        boolean valid = underTest.isTokenValid(token, otherUser);

        // then
        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("AC-4: extractUsername throws InvalidTokenException for a malformed token")
    void should_throwInvalidTokenException_when_tokenIsMalformed() {
        // given
        String malformedToken = "not.a.valid.jwt.token";

        // when / then
        assertThatThrownBy(() -> underTest.extractUsername(malformedToken))
                .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    @DisplayName("AC-4: extractUsername throws InvalidTokenException for an expired token")
    void should_throwInvalidTokenException_when_tokenIsExpired() {
        // given — zero-second expiry to force immediate expiration
        JwtService shortLivedService = new JwtService(TEST_SECRET, 0L, 0L);
        String expiredToken = shortLivedService.generateAccessToken(userDetails);

        // when / then
        assertThatThrownBy(() -> shortLivedService.extractUsername(expiredToken))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("expired");
    }

    @Test
    @DisplayName("getAccessTokenExpirySeconds returns the configured value")
    void should_returnConfiguredExpiry_when_getAccessTokenExpirySecondsCalled() {
        // when
        long expiry = underTest.getAccessTokenExpirySeconds();

        // then
        assertThat(expiry).isEqualTo(1800L);
    }
}
