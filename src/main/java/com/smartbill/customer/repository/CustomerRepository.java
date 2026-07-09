package com.smartbill.customer.repository;

import com.smartbill.customer.entity.Customer;
import com.smartbill.customer.enums.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    /**
     * Used while creating a customer.
     */
    boolean existsByMerchantIdAndCustomerCode(UUID merchantId,
                                              String customerCode);

    /**
     * Used while creating a customer.
     */
    boolean existsByEmail(String email);

    /**
     * Used while updating a customer.
     */
    boolean existsByEmailAndIdNot(String email,
                                  UUID id);

    /**
     * Used to fetch a customer by business key.
     * (May be useful in future APIs.)
     */
    Optional<Customer> findByMerchantIdAndCustomerCode(UUID merchantId,
                                                       String customerCode);

    /**
     * Used in GET /customers/merchant/{merchantId}
     */
    List<Customer> findByMerchantId(UUID merchantId);

    /**
     * Will be useful for filtering customers by status.
     */
    List<Customer> findByMerchantIdAndStatus(UUID merchantId,
                                             CustomerStatus status);

}