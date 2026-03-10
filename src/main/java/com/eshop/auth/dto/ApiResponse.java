package com.eshop.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Standard envelope for all API responses.
 *
 * <p>Every endpoint returns this structure so consumers can uniformly detect
 * success or failure and extract the typed data payload.</p>
 *
 * @param <T> the type of the {@code data} payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * {@code true} when the request was processed without error; {@code false} otherwise.
     */
    private boolean success;

    /**
     * The response payload. {@code null} on failure responses.
     */
    private T data;

    /**
     * Human-readable message describing the outcome.
     */
    private String message;

    /**
     * Application-level error code on failure; {@code null} on success.
     */
    private String errorCode;

    /**
     * UTC timestamp at which this response was generated.
     */
    @Builder.Default
    private Instant timestamp = Instant.now();

    /**
     * Builds a successful {@link ApiResponse} wrapping the given data payload.
     *
     * @param <T>  the payload type
     * @param data the payload to wrap
     * @return a successful response envelope
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .build();
    }

    /**
     * Builds a failure {@link ApiResponse} with the given message and error code.
     *
     * @param <T>       the payload type (unused on failure)
     * @param message   human-readable failure description
     * @param errorCode application-level error code
     * @return a failure response envelope
     */
    public static <T> ApiResponse<T> failure(String message, String errorCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }
}
