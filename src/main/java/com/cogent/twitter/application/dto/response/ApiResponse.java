package com.cogent.twitter.application.dto.response;

/**
 * Uniform envelope for every REST response.
 *
 * <pre>
 * {
 *   "success": true,
 *   "message": "Tweet posted successfully",
 *   "data": { ... }
 * }
 * </pre>
 *
 * Static factory methods keep call-sites concise while the record itself
 * remains a plain immutable data carrier.
 */
public record ApiResponse<T>(
        boolean success,
        String  message,
        T       data
) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, null, data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}