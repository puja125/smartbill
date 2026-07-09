package com.smartbill.merchant.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MerchantEventListener {

    @EventListener
    public void handleMerchantCreated(MerchantCreatedEvent event) {

        log.info(
                "Merchant Created Event received {}",
                event.merchantId()
        );
    }

}
