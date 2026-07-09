package com.smartbill.customer.service;

import com.smartbill.customer.dto.request.CreateCustomerRequest;
import com.smartbill.customer.dto.request.UpdateCustomerRequest;
import com.smartbill.customer.dto.response.CustomerResponse;
import com.smartbill.customer.enums.CustomerStatus;

import java.util.List;
import java.util.UUID;

public interface CustomerService {

    CustomerResponse createCustomer(CreateCustomerRequest request);

    CustomerResponse getCustomer(UUID id);

    List<CustomerResponse> getAllCustomers();

    List<CustomerResponse> getCustomersByMerchant(UUID merchantId);

    CustomerResponse updateCustomer(UUID id,
                                    UpdateCustomerRequest request);

    void deleteCustomer(UUID id);

    CustomerResponse changeCustomerStatus(UUID id,
                                          CustomerStatus status);

}