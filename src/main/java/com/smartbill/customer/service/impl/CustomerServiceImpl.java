package com.smartbill.customer.service.impl;

import com.smartbill.customer.dto.request.CreateCustomerRequest;
import com.smartbill.customer.dto.request.UpdateCustomerRequest;
import com.smartbill.customer.dto.response.CustomerResponse;
import com.smartbill.customer.entity.Customer;
import com.smartbill.customer.enums.CustomerStatus;
import com.smartbill.customer.exception.CustomerNotFoundException;
import com.smartbill.customer.exception.DuplicateCustomerCodeException;
import com.smartbill.customer.exception.DuplicateCustomerEmailException;
import com.smartbill.customer.mapper.CustomerMapper;
import com.smartbill.customer.repository.CustomerRepository;
import com.smartbill.customer.service.CustomerService;
import com.smartbill.merchant.entity.Merchant;
import com.smartbill.merchant.exception.MerchantNotFoundException;
import com.smartbill.merchant.repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;
    private final MerchantRepository merchantRepository;
    private final CustomerMapper mapper;

    @Override
    public CustomerResponse createCustomer(CreateCustomerRequest request) {

        log.info("Creating customer with code {}", request.customerCode());


        Merchant merchant = merchantRepository.findById(request.merchantId())
                .orElseThrow(() ->
                        new MerchantNotFoundException(request.merchantId()));
        validateCustomerCode(request.merchantId(), request.customerCode());
        validateEmail(request.email());

        Customer customer = mapper.toEntity(request);

        customer.setStatus(CustomerStatus.ACTIVE);

        Customer savedCustomer = repository.save(customer);

        log.info("Customer created successfully. Id={}", savedCustomer.getId());

        return mapper.toResponse(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(UUID id) {

        return mapper.toResponse(findCustomer(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {

        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getCustomersByMerchant(UUID merchantId) {

        return repository.findByMerchantId(merchantId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public CustomerResponse updateCustomer(UUID id,
                                           UpdateCustomerRequest request) {

        Customer customer = findCustomer(id);

        validateEmailForUpdate(request.email(), id);

        mapper.updateEntity(request, customer);

        Customer updatedCustomer = repository.save(customer);

        log.info("Customer updated successfully. Id={}", id);

        return mapper.toResponse(updatedCustomer);
    }

    @Override
    public void deleteCustomer(UUID id) {

        Customer customer = findCustomer(id);

        repository.delete(customer);

        log.info("Customer deleted successfully. Id={}", id);
    }

    @Override
    public CustomerResponse changeCustomerStatus(UUID id,
                                                 CustomerStatus status) {

        Customer customer = findCustomer(id);

        customer.setStatus(status);

        Customer updatedCustomer = repository.save(customer);

        log.info("Customer status changed to {}. Id={}", status, id);

        return mapper.toResponse(updatedCustomer);
    }

    private Customer findCustomer(UUID id) {

        return repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private void validateCustomerCode(UUID merchantId,
                                      String customerCode) {

        if (repository.existsByMerchantIdAndCustomerCode(
                merchantId,
                customerCode)) {

            throw new DuplicateCustomerCodeException(customerCode);
        }
    }

    private void validateEmail(String email) {

        if (email != null &&
                repository.existsByEmail(email)) {

            throw new DuplicateCustomerEmailException(email);
        }
    }

    private void validateEmailForUpdate(String email,
                                        UUID id) {

        if (email != null &&
                repository.existsByEmailAndIdNot(email, id)) {

            throw new DuplicateCustomerEmailException(email);
        }
    }

}