package com.rs2.service.core.rest.dto;

import java.util.List;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public record RestError(
        int code,
        String status,
        List<String> reasons
) {

    public RestError(HttpStatus httpStatus, String status, List<String> reasons) {
        this(httpStatus.value(), status, reasons);
    }

    public RestError(HttpStatus httpStatus, List<String> reasons) {
        this(httpStatus.value(), httpStatus.getReasonPhrase(), reasons);
    }
}
