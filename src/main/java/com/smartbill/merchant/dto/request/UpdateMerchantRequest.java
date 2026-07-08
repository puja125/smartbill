package com.smartbill.merchant.dto.request;

import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.enums.MerchantType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateMerchantRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        MerchantType merchantType,

        @Size(max = 100)
        String contactPerson,

        @Email
        @Size(max = 255)
        String contactEmail,

        @Size(max = 20)
        String contactPhone,

        MerchantStatus status,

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
        String postalCode

) {
}