package com.smartbill.merchant.service;

import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.entity.Merchant;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.exception.MerchantAlreadyExistsException;
import com.smartbill.merchant.exception.MerchantEmailAlreadyExistsException;
import com.smartbill.merchant.exception.MerchantNotFoundException;
import com.smartbill.merchant.mapper.MerchantMapper;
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
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository merchantRepository;
    private final MerchantMapper merchantMapper;

    @Override
    @Transactional
    public MerchantResponse createMerchant(CreateMerchantRequest request) {

        log.info("Creating merchant with merchantCode={}", request.merchantCode());

        validateMerchant(request);

        Merchant merchant = merchantMapper.toEntity(request);

        Merchant savedMerchant = merchantRepository.save(merchant);

        log.info("Merchant created successfully with id={}", savedMerchant.getId());

        return merchantMapper.toResponse(savedMerchant);
    }

    @Override
    @Transactional(readOnly = true)
    public MerchantResponse getMerchant(UUID id) {

        log.debug("Fetching merchant with id={}", id);

        return merchantMapper.toResponse(getMerchantById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MerchantResponse> getAllMerchants() {

        log.debug("Fetching all merchants");

        return merchantRepository.findAll()
                .stream()
                .map(merchantMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public MerchantResponse updateMerchant(UUID id,
                                           UpdateMerchantRequest request) {

        log.info("Updating merchant with id={}", id);

        Merchant merchant = getMerchantById(id);

        merchantMapper.updateMerchant(request, merchant);

        Merchant updatedMerchant = merchantRepository.save(merchant);

        log.info("Merchant updated successfully with id={}", id);

        return merchantMapper.toResponse(updatedMerchant);
    }

    @Override
    @Transactional
    public void deleteMerchant(UUID id) {

        log.warn("Deleting merchant with id={}", id);

        Merchant merchant = getMerchantById(id);

        merchantRepository.delete(merchant);

        log.info("Merchant deleted successfully with id={}", id);
    }

    @Override
    @Transactional
    public MerchantResponse changeMerchantStatus(UUID id,
                                                 MerchantStatus status) {

        log.info("Changing merchant status. id={}, newStatus={}", id, status);

        Merchant merchant = getMerchantById(id);

        merchant.setStatus(status);

        Merchant updatedMerchant = merchantRepository.save(merchant);

        log.info("Merchant status updated successfully. id={}", id);

        return merchantMapper.toResponse(updatedMerchant);
    }

    /**
     * Finds merchant by id or throws exception.
     */
    private Merchant getMerchantById(UUID id) {

        return merchantRepository.findById(id)
                .orElseThrow(() -> new MerchantNotFoundException(id));
    }

    /**
     * Validates business rules before creating merchant.
     */
    private void validateMerchant(CreateMerchantRequest request) {

        if (merchantRepository.existsByMerchantCode(request.merchantCode())) {
            throw new MerchantAlreadyExistsException(request.merchantCode());
        }

        if (request.contactEmail() != null
                && merchantRepository.existsByContactEmail(request.contactEmail())) {

            throw new MerchantEmailAlreadyExistsException(request.contactEmail());
        }
    }
}