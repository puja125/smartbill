package com.smartbill.merchant.event;

import java.util.UUID;

public record MerchantCreatedEvent(
        UUID merchantId,
        String merchantCode
) {
}