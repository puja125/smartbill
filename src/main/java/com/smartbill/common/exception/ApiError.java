package com.smartbill.common.exception;

import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record ApiError(

        Instant timestamp,

        int status,

        String error,

        String message,

        String path,

        List<String> validationErrors

) {
}