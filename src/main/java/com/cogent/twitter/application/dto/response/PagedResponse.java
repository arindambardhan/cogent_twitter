package com.cogent.twitter.application.dto.response;

import java.util.List;

/**
 * Generic paginated response wrapper.
 *
 * @param <T> the element type in the page
 */
public record PagedResponse<T>(
        List<T> content,
        int     page,
        int     size,
        long    totalElements,
        int     totalPages,
        boolean last
) {}