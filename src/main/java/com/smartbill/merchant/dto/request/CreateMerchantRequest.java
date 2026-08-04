package com.smartbill.merchant.dto.request;

import com.smartbill.merchant.enums.MerchantType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(
        description = "Unique merchant code",
        example = "MERCHANT001"
)
public record CreateMerchantRequest(

        @NotBlank
        @Size(max = 100)
        String merchantCode,

        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(
                description = "Merchant Type",
                example = "UTILITY"
        )
        @NotNull
        MerchantType merchantType,

        @Size(max = 100)
        String contactPerson,

        @Email
        @Size(max = 255)
        String contactEmail,

        @Size(max = 20)
        String contactPhone,

        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String state,

        @Size(max = 100)
        String country,

        @Size(max = 20)
        String postalCode,

        @NotBlank
        @Size(min = 4, max = 100)
       String username,

        @NotBlank
        @Size(min = 8, max = 100)
        String password

) {
}