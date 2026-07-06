package com.smartbill.customer.service;

import com.smartbill.customer.dto.request.CreateCustomerRequest;
import com.smartbill.customer.dto.response.CustomerResponse;

public interface CustomerService {

    CustomerResponse createCustomer(CreateCustomerRequest request);

}