package com.eshop.auth.service;

import com.eshop.auth.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Service responsible for generating and validating JWT tokens.
 *
 * <p>Uses JJWT 0.12.x with HS256 algorithm. Secret is injected from
 * {@code eshop.jwt.secret} in application.yml — never hardcoded.</p>
 */
@Service
@Slf4j
public class JwtService {

    private final SecretKey signingKey;
    private final long accessTokenExpirySeconds;
    private final long refreshTokenExpirySeconds;

    /**
     * Constructs a {@link JwtService} with externally configured token settings.
     *
     * @param secret                    the HMAC-SHA256 signing secret; must be at least 256 bits
     * @param accessTokenExpirySeconds  expiry duration for access tokens in seconds
     * @param refreshTokenExpirySeconds expiry duration for refresh tokens in seconds
     */
    public JwtService(
            @Value("${eshop.jwt.secret}") String secret,
            @Value("${eshop.jwt.access-token-expiry:1800}") long accessTokenExpirySeconds,
            @Value("${eshop.jwt.refresh-token-expiry:604800}") long refreshTokenExpirySeconds) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirySeconds = accessTokenExpirySeconds;
        this.refreshTokenExpirySeconds = refreshTokenExpirySeconds;
    }

    /**
     * Generates a short-lived JWT access token for the given user.
     *
     * @param userDetails the authenticated user's details
     * @return a signed JWT access token string
     */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "access");
        return buildToken(claims, userDetails.getUsername(), accessTokenExpirySeconds);
    }

    /**
     * Generates a long-lived JWT refresh token for the given user.
     *
     * @param userDetails the authenticated user's details
     * @return a signed JWT refresh token string
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        return buildToken(claims, userDetails.getUsername(), refreshTokenExpirySeconds);
    }

    /**
     * Extracts the subject (username / email) from a JWT token.
     *
     * @param token the JWT string to inspect
     * @return the subject claim value
     * @throws InvalidTokenException if the token is expired or malformed
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Validates that a JWT token belongs to the given user and has not expired.
     *
     * @param token       the JWT string to validate
     * @param userDetails the user whose identity the token should carry
     * @return {@code true} if the token is valid for the given user
     * @throws InvalidTokenException if the token is expired or malformed
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /**
     * Checks whether a JWT token has passed its expiry time.
     *
     * @param token the JWT string to check
     * @return {@code true} if the token is expired
     * @throws InvalidTokenException if the token cannot be parsed
     */
    public boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    /**
     * Returns the configured access token expiry duration in seconds.
     *
     * @return access token lifetime in seconds
     */
    public long getAccessTokenExpirySeconds() {
        return accessTokenExpirySeconds;
    }

    // --- private helpers ---

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            log.warn("JWT token has expired");
            throw new InvalidTokenException("Token has expired", ex);
        } catch (JwtException ex) {
            log.warn("JWT token is malformed or signature invalid");
            throw new InvalidTokenException("Token is invalid or malformed", ex);
        }
    }

    private String buildToken(Map<String, Object> extraClaims, String subject, long expirySeconds) {
        long nowMillis = System.currentTimeMillis();
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(nowMillis + expirySeconds * 1000L))
                .signWith(signingKey)
                .compact();
    }
}
