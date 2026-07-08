package com.smartbill.merchant.dto.response;

import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.enums.MerchantType;

import java.util.UUID;

public record MerchantResponse(

        UUID id,

        String merchantCode,

        String name,

        MerchantType merchantType,

        String contactPerson,

        String contactEmail,

        String contactPhone,

        MerchantStatus status,

        String addressLine1,

        String addressLine2,

        String city,

        String state,

        String country,

        String postalCode

) {
}