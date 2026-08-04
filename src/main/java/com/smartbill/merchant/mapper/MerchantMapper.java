package com.smartbill.merchant.mapper;

import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.entity.Merchant;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MerchantMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "address.addressLine1", source = "addressLine1")
    @Mapping(target = "address.addressLine2", source = "addressLine2")
    @Mapping(target = "address.city", source = "city")
    @Mapping(target = "address.state", source = "state")
    @Mapping(target = "address.country", source = "country")
    @Mapping(target = "address.postalCode", source = "postalCode")
    Merchant toEntity(CreateMerchantRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "merchantCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "keycloakUserId", ignore = true)
    @Mapping(target = "address.addressLine1", source = "addressLine1")
    @Mapping(target = "address.addressLine2", source = "addressLine2")
    @Mapping(target = "address.city", source = "city")
    @Mapping(target = "address.state", source = "state")
    @Mapping(target = "address.country", source = "country")
    @Mapping(target = "address.postalCode", source = "postalCode")
    void updateEntity(UpdateMerchantRequest request,
                      @MappingTarget Merchant merchant);

    @Mapping(target = "addressLine1", source = "address.addressLine1")
    @Mapping(target = "addressLine2", source = "address.addressLine2")
    @Mapping(target = "city", source = "address.city")
    @Mapping(target = "state", source = "address.state")
    @Mapping(target = "country", source = "address.country")
    @Mapping(target = "postalCode", source = "address.postalCode")
    MerchantResponse toResponse(Merchant merchant);

}