package com.smartbill.merchant.mapper;

import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.entity.Address;
import com.smartbill.merchant.entity.Merchant;
import com.smartbill.merchant.enums.MerchantStatus;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MerchantMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", expression = "java(MerchantStatus.ACTIVE)")
    @Mapping(target = "address", source = ".")
    Merchant toEntity(CreateMerchantRequest request);

    @Mapping(target = "addressLine1", source = "address.addressLine1")
    @Mapping(target = "addressLine2", source = "address.addressLine2")
    @Mapping(target = "city", source = "address.city")
    @Mapping(target = "state", source = "address.state")
    @Mapping(target = "country", source = "address.country")
    @Mapping(target = "postalCode", source = "address.postalCode")
    MerchantResponse toResponse(Merchant merchant);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "merchantCode", ignore = true)
    @Mapping(target = "address", source = ".")
    void updateMerchant(UpdateMerchantRequest request,
                        @MappingTarget Merchant merchant);

    default Address map(CreateMerchantRequest request) {
        return Address.builder()
                .addressLine1(request.addressLine1())
                .addressLine2(request.addressLine2())
                .city(request.city())
                .state(request.state())
                .country(request.country())
                .postalCode(request.postalCode())
                .build();
    }

    default Address map(UpdateMerchantRequest request) {
        return Address.builder()
                .addressLine1(request.addressLine1())
                .addressLine2(request.addressLine2())
                .city(request.city())
                .state(request.state())
                .country(request.country())
                .postalCode(request.postalCode())
                .build();
    }
}