package com.jeevitha.inventory.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ApiResponse — standardized wrapper for all API responses.
 *
 * Every endpoint returns this format so clients always know where to look:
 *   { "success": true/false, "message": "...", "data": {...} }
 *
 * This is a common enterprise pattern — IBM delivery teams use consistent
 * response envelopes across microservices for easier client integration.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    // Factory method for success responses
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    // Factory method for error responses
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
