package com.smartbill.customer.dto.response;

import com.smartbill.customer.enums.CustomerStatus;

import java.util.UUID;

public record CustomerResponse(

        UUID id,

        UUID merchantId,

        String customerCode,

        String firstName,

        String lastName,

        String email,

        String phone,

        CustomerStatus status

) {
}