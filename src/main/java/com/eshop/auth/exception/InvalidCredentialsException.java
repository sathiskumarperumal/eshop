package com.eshop.auth.exception;

/**
 * Thrown when a login attempt fails due to unrecognised email or incorrect password.
 *
 * <p>Maps to HTTP 401 Unauthorized in the global exception handler.
 * The message is intentionally generic to avoid credential enumeration.</p>
 */
public class InvalidCredentialsException extends RuntimeException {

    /**
     * Constructs an {@link InvalidCredentialsException} with the standard message.
     */
    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
