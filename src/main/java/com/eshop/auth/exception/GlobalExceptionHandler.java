package com.eshop.auth.exception;

import com.eshop.auth.dto.ApiResponse;
import com.eshop.auth.product.exception.ProductNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Centralised REST exception handler for the authentication and product services.
 *
 * <p>Catches domain exceptions and validation errors, mapping them to structured
 * {@link ApiResponse} envelopes with appropriate HTTP status codes.
 * Internal stack traces are never exposed to the client.</p>
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles invalid login credentials.
     *
     * @param ex the exception thrown by the authentication service
     * @return a 401 response with a generic error message
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleInvalidCredentials(InvalidCredentialsException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return ApiResponse.failure(ex.getMessage(), "INVALID_CREDENTIALS");
    }

    /**
     * Handles expired or malformed JWT tokens.
     *
     * @param ex the exception thrown by the JWT service or filter
     * @return a 401 response indicating the token is invalid
     */
    @ExceptionHandler(InvalidTokenException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleInvalidToken(InvalidTokenException ex) {
        log.warn("Token validation failed: {}", ex.getMessage());
        return ApiResponse.failure(ex.getMessage(), "INVALID_TOKEN");
    }

    /**
     * Handles the case when a requested product is not found in the catalogue.
     *
     * @param ex the exception thrown by the product service
     * @return a 404 response with the product-not-found message
     */
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleProductNotFound(ProductNotFoundException ex) {
        log.warn("Product not found: {}", ex.getMessage());
        return ApiResponse.failure("Product not found", "PRODUCT_NOT_FOUND");
    }

    /**
     * Handles bean validation failures on request DTOs.
     *
     * @param ex the validation exception containing field errors
     * @return a 400 response listing the first validation error per field
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("Validation failed: {}", message);
        return ApiResponse.failure(message, "VALIDATION_ERROR");
    }

    /**
     * Catch-all handler for unexpected exceptions.
     *
     * @param ex the unexpected exception
     * @return a 500 response with a generic message; the original cause is logged
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ApiResponse.failure("An unexpected error occurred", "INTERNAL_ERROR");
    }
}
