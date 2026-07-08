package com.smartbill.merchant.exception;

public class MerchantEmailAlreadyExistsException extends RuntimeException {

    public MerchantEmailAlreadyExistsException(String email) {
        super("Merchant already exists with email : " + email);
    }
}