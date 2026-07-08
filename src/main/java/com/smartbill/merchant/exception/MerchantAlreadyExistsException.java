package com.smartbill.merchant.exception;

public class MerchantAlreadyExistsException extends RuntimeException {

    public MerchantAlreadyExistsException(String merchantCode) {
        super("Merchant already exists with merchant code : " + merchantCode);
    }
}