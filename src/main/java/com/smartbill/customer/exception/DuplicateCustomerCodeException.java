package com.smartbill.customer.exception;

public class DuplicateCustomerCodeException extends RuntimeException {

    public DuplicateCustomerCodeException(String customerCode) {
        super("Customer already exists with code : " + customerCode);
    }
}