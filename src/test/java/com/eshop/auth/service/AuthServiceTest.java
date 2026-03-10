package com.eshop.auth.service;

import com.eshop.auth.dto.LoginRequest;
import com.eshop.auth.dto.LoginResponse;
import com.eshop.auth.dto.RefreshTokenRequest;
import com.eshop.auth.dto.RefreshTokenResponse;
import com.eshop.auth.exception.InvalidCredentialsException;
import com.eshop.auth.exception.InvalidTokenException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthService}.
 *
 * <p>Covers AC-1 (successful login), AC-2 (invalid credentials),
 * and AC-5 (successful token refresh).</p>
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService underTest;

    private static final String TEST_EMAIL = "user@eshop.com";
    private static final String TEST_PASSWORD = "User@1234";
    private static final String MOCK_ACCESS_TOKEN = "mock.access.token";
    private static final String MOCK_REFRESH_TOKEN = "mock.refresh.token";

    private UserDetails buildUserDetails() {
        return User.builder()
                .username(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .authorities(Collections.emptyList())
                .build();
    }

    // --- login() ---

    @Test
    @DisplayName("AC-1: login returns accessToken and refreshToken when credentials are valid")
    void should_returnTokens_when_loginWithValidCredentials() {
        // given
        LoginRequest request = new LoginRequest(TEST_EMAIL, TEST_PASSWORD);
        UserDetails userDetails = buildUserDetails();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userDetailsService.loadUserByUsername(TEST_EMAIL)).thenReturn(userDetails);
        when(jwtService.generateAccessToken(userDetails)).thenReturn(MOCK_ACCESS_TOKEN);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(MOCK_REFRESH_TOKEN);
        when(jwtService.getAccessTokenExpirySeconds()).thenReturn(1800L);

        // when
        LoginResponse response = underTest.login(request);

        // then
        assertThat(response.getAccessToken()).isEqualTo(MOCK_ACCESS_TOKEN);
        assertThat(response.getRefreshToken()).isEqualTo(MOCK_REFRESH_TOKEN);
        assertThat(response.getExpiresIn()).isEqualTo(1800L);
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        verify(authenticationManager, times(1)).authenticate(any());
    }

    @Test
    @DisplayName("AC-2: login throws InvalidCredentialsException when password is wrong")
    void should_throwInvalidCredentialsException_when_passwordIsWrong() {
        // given
        LoginRequest request = new LoginRequest(TEST_EMAIL, "wrongPassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // when / then
        assertThatThrownBy(() -> underTest.login(request))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid credentials");
    }

    @Test
    @DisplayName("AC-2: login throws InvalidCredentialsException when email does not exist")
    void should_throwInvalidCredentialsException_when_emailDoesNotExist() {
        // given
        LoginRequest request = new LoginRequest("unknown@eshop.com", TEST_PASSWORD);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // when / then
        assertThatThrownBy(() -> underTest.login(request))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("login throws InvalidCredentialsException when input is null email")
    void should_throwInvalidCredentialsException_when_emailIsNull() {
        // given
        LoginRequest request = new LoginRequest(null, TEST_PASSWORD);

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // when / then
        assertThatThrownBy(() -> underTest.login(request))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    // --- refresh() ---

    @Test
    @DisplayName("AC-5: refresh returns new accessToken when refresh token is valid")
    void should_returnNewAccessToken_when_refreshTokenIsValid() {
        // given
        RefreshTokenRequest request = new RefreshTokenRequest(MOCK_REFRESH_TOKEN);
        UserDetails userDetails = buildUserDetails();

        when(jwtService.extractUsername(MOCK_REFRESH_TOKEN)).thenReturn(TEST_EMAIL);
        when(userDetailsService.loadUserByUsername(TEST_EMAIL)).thenReturn(userDetails);
        when(jwtService.isTokenValid(MOCK_REFRESH_TOKEN, userDetails)).thenReturn(true);
        when(jwtService.generateAccessToken(userDetails)).thenReturn(MOCK_ACCESS_TOKEN);
        when(jwtService.getAccessTokenExpirySeconds()).thenReturn(1800L);

        // when
        RefreshTokenResponse response = underTest.refresh(request);

        // then
        assertThat(response.getAccessToken()).isEqualTo(MOCK_ACCESS_TOKEN);
        assertThat(response.getExpiresIn()).isEqualTo(1800L);
        verify(jwtService, times(1)).generateAccessToken(userDetails);
    }

    @Test
    @DisplayName("AC-4: refresh throws InvalidTokenException when refresh token is expired")
    void should_throwInvalidTokenException_when_refreshTokenIsExpired() {
        // given
        RefreshTokenRequest request = new RefreshTokenRequest(MOCK_REFRESH_TOKEN);
        UserDetails userDetails = buildUserDetails();

        when(jwtService.extractUsername(MOCK_REFRESH_TOKEN)).thenReturn(TEST_EMAIL);
        when(userDetailsService.loadUserByUsername(TEST_EMAIL)).thenReturn(userDetails);
        when(jwtService.isTokenValid(MOCK_REFRESH_TOKEN, userDetails)).thenReturn(false);

        // when / then
        assertThatThrownBy(() -> underTest.refresh(request))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("expired or invalid");
    }

    @Test
    @DisplayName("AC-4: refresh throws InvalidTokenException when refresh token is malformed")
    void should_throwInvalidTokenException_when_refreshTokenIsMalformed() {
        // given
        RefreshTokenRequest request = new RefreshTokenRequest("malformed.token");

        when(jwtService.extractUsername("malformed.token"))
                .thenThrow(new InvalidTokenException("Token is invalid or malformed"));

        // when / then
        assertThatThrownBy(() -> underTest.refresh(request))
                .isInstanceOf(InvalidTokenException.class);
    }
}
