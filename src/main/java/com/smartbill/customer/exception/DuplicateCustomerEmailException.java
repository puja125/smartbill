package com.smartbill.customer.exception;

public class DuplicateCustomerEmailException extends RuntimeException {

    public DuplicateCustomerEmailException(String email) {
        super("Customer already exists with email : " + email);
    }
}