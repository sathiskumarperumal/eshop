package com.eshop.auth.exception;

/**
 * Thrown when a JWT token is expired, malformed, or fails signature validation.
 *
 * <p>Maps to HTTP 401 Unauthorized in the global exception handler.</p>
 */
public class InvalidTokenException extends RuntimeException {

    /**
     * Constructs an {@link InvalidTokenException} with the given detail message.
     *
     * @param message a description of why the token was rejected
     */
    public InvalidTokenException(String message) {
        super(message);
    }

    /**
     * Constructs an {@link InvalidTokenException} wrapping a lower-level cause.
     *
     * @param message a description of why the token was rejected
     * @param cause   the underlying exception from the JWT library
     */
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
