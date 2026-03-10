package com.eshop.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * In-memory implementation of {@link UserDetailsService} for the Eshop platform.
 *
 * <p>Seeds two pre-configured users at application startup:
 * <ul>
 *   <li>{@code admin@eshop.com} with role {@code ROLE_ADMIN}</li>
 *   <li>{@code user@eshop.com} with role {@code ROLE_USER}</li>
 * </ul>
 * Passwords are stored as BCrypt hashes — never in plain text.</p>
 */
@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final Map<String, UserDetails> userStore;

    /**
     * Constructs the {@link UserDetailsServiceImpl} and seeds the in-memory user store.
     *
     * @param passwordEncoder the BCrypt encoder used to hash seed passwords
     */
    public UserDetailsServiceImpl(PasswordEncoder passwordEncoder) {
        userStore = Map.of(
                "admin@eshop.com",
                User.builder()
                        .username("admin@eshop.com")
                        .password(passwordEncoder.encode("Admin@1234"))
                        .roles("ADMIN")
                        .build(),
                "user@eshop.com",
                User.builder()
                        .username("user@eshop.com")
                        .password(passwordEncoder.encode("User@1234"))
                        .roles("USER")
                        .build()
        );
        log.info("In-memory user store initialised with {} users", userStore.size());
    }

    /**
     * Loads a {@link UserDetails} record by email address.
     *
     * @param email the email address used as the username identifier
     * @return the matching {@link UserDetails} record
     * @throws UsernameNotFoundException if no user exists with the given email
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserDetails userDetails = userStore.get(email);
        if (userDetails == null) {
            log.warn("User not found for email: {}", email);
            throw new UsernameNotFoundException("User not found: " + email);
        }
        return userDetails;
    }
}
