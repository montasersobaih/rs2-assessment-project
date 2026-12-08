package com.rs2.service.core.rest.dto;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public record RestResponse<T>(
        boolean success,
        T data,
        RestError error,
        RestMetadata metadata
) {

    public RestResponse(T data) {
        this(true, data, null, null);
    }

    public RestResponse(T data, RestMetadata metadata) {
        this(true, data, null, metadata);
    }

    public RestResponse(RestError error) {
        this(false, null, error, null);
    }
}
