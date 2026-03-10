package com.eshop.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Standalone configuration providing the {@link PasswordEncoder} bean.
 *
 * <p>Extracting {@link PasswordEncoder} from {@link SecurityConfig} into its own
 * {@link Configuration} class breaks the circular dependency:
 * {@code SecurityConfig} → {@code UserDetailsServiceImpl} → {@code PasswordEncoder}
 * → {@code SecurityConfig}. With this class, {@code PasswordEncoder} has no
 * dependency on {@code SecurityConfig} and can be instantiated first.</p>
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * Provides a BCrypt-based password encoder for credential hashing.
     *
     * @return a {@link BCryptPasswordEncoder} with default strength (10 rounds)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
