package com.smartbill.customer.mapper;

import com.smartbill.customer.dto.request.CreateCustomerRequest;
import com.smartbill.customer.dto.response.CustomerResponse;
import com.smartbill.customer.entity.Customer;
import com.smartbill.customer.enums.CustomerStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        imports = CustomerStatus.class)
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status",
            expression = "java(CustomerStatus.ACTIVE)")
    Customer toEntity(CreateCustomerRequest request);

    CustomerResponse toResponse(Customer customer);

}