package com.smartbill.merchant.service;

import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.enums.MerchantStatus;

import java.util.List;
import java.util.UUID;

public interface MerchantService {

    MerchantResponse createMerchant(CreateMerchantRequest request);

    MerchantResponse getMerchant(UUID id);

    List<MerchantResponse> getAllMerchants();

    MerchantResponse updateMerchant(UUID id,
                                    UpdateMerchantRequest request);

    void deleteMerchant(UUID id);

    MerchantResponse changeMerchantStatus(UUID id,
                                          MerchantStatus status);
}