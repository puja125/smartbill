package com.smartbill.customer.service.impl;

import com.smartbill.customer.dto.request.CreateCustomerRequest;
import com.smartbill.customer.dto.response.CustomerResponse;
import com.smartbill.customer.entity.Customer;
import com.smartbill.customer.mapper.CustomerMapper;
import com.smartbill.customer.repository.CustomerRepository;
import com.smartbill.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    @Override
    public CustomerResponse createCustomer(CreateCustomerRequest request) {

        Customer customer = mapper.toEntity(request);

        customer = repository.save(customer);

        return mapper.toResponse(customer);
    }
}