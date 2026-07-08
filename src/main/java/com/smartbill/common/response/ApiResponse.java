package com.smartbill.common.response;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ApiResponse<T>(

        boolean success,

        String message,

        T data,

        Instant timestamp

) {
}