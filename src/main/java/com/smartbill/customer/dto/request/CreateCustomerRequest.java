package com.smartbill.customer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;


@Schema(
        description = "Unique customer code",
        example = "TATAPOWER001"
)
public record CreateCustomerRequest(

        @NotNull
        UUID merchantId,

        @NotBlank
        @Size(max = 100)
        String customerCode,

        @NotBlank
        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        @Email
        String email,

        @Size(max = 20)
        String phone

) {
}