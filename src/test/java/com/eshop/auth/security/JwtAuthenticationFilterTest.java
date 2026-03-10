package com.eshop.auth.security;

import com.eshop.auth.exception.InvalidTokenException;
import com.eshop.auth.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link JwtAuthenticationFilter}.
 *
 * <p>Covers AC-3 (no Authorization header passes through unauthenticated)
 * and AC-4 (expired/malformed token does not set security context).</p>
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter underTest;

    @Test
    @DisplayName("AC-3: Filter passes request through without authentication when Authorization header is absent")
    void should_passRequestThrough_when_authorizationHeaderIsAbsent() throws Exception {
        // given
        when(request.getHeader("Authorization")).thenReturn(null);
        SecurityContextHolder.clearContext();

        // when
        underTest.doFilterInternal(request, response, filterChain);

        // then
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("AC-3: Filter passes request through without authentication when header is not Bearer")
    void should_passRequestThrough_when_authorizationHeaderIsNotBearer() throws Exception {
        // given
        when(request.getHeader("Authorization")).thenReturn("Basic dXNlcjpwYXNz");
        SecurityContextHolder.clearContext();

        // when
        underTest.doFilterInternal(request, response, filterChain);

        // then
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("AC-4: Filter does not set SecurityContext and continues chain when token is malformed")
    void should_notSetSecurityContext_when_tokenIsMalformed() throws Exception {
        // given
        when(request.getHeader("Authorization")).thenReturn("Bearer malformed.token");
        when(jwtService.extractUsername("malformed.token"))
                .thenThrow(new InvalidTokenException("Token is invalid or malformed"));
        SecurityContextHolder.clearContext();

        // when
        underTest.doFilterInternal(request, response, filterChain);

        // then
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("AC-1: Filter sets SecurityContext when a valid Bearer token is provided")
    void should_setSecurityContext_when_validBearerTokenProvided() throws Exception {
        // given
        String validToken = "valid.jwt.token";
        String username = "user@eshop.com";
        UserDetails userDetails = User.builder()
                .username(username)
                .password("password")
                .authorities(Collections.emptyList())
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtService.extractUsername(validToken)).thenReturn(username);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
        when(jwtService.isTokenValid(validToken, userDetails)).thenReturn(true);
        SecurityContextHolder.clearContext();

        // when
        underTest.doFilterInternal(request, response, filterChain);

        // then
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo(username);

        // cleanup
        SecurityContextHolder.clearContext();
    }
}
