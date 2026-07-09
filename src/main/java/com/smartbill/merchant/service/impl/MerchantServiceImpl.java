package com.smartbill.merchant.service.impl;

import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.entity.Merchant;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.event.MerchantCreatedEvent;
import com.smartbill.merchant.exception.MerchantEmailAlreadyExistsException;
import com.smartbill.merchant.exception.MerchantAlreadyExistsException;
import com.smartbill.merchant.exception.MerchantNotFoundException;
import com.smartbill.merchant.mapper.MerchantMapper;
import com.smartbill.merchant.repository.MerchantRepository;
import com.smartbill.merchant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository repository;
    private final MerchantMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public MerchantResponse createMerchant(CreateMerchantRequest request) {

        log.info("Creating merchant with code {}", request.merchantCode());

        validateMerchantCode(request.merchantCode());

        validateContactEmail(request.contactEmail());

        Merchant merchant = mapper.toEntity(request);

        Merchant savedMerchant = repository.save(merchant);

        eventPublisher.publishEvent(
                new MerchantCreatedEvent(
                        savedMerchant.getId(),
                        savedMerchant.getMerchantCode()
                )
        );

        log.info("Merchant created successfully. Id={}", savedMerchant.getId());

        return mapper.toResponse(savedMerchant);
    }

    @Override
    @Transactional(readOnly = true)
    public MerchantResponse getMerchant(UUID id) {

        Merchant merchant = findMerchant(id);

        return mapper.toResponse(merchant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MerchantResponse> getAllMerchants() {

        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public MerchantResponse updateMerchant(UUID id,
                                           UpdateMerchantRequest request) {

        Merchant merchant = findMerchant(id);

        validateContactEmailForUpdate(request.contactEmail(), id);

        mapper.updateEntity(request, merchant);

        Merchant updatedMerchant = repository.save(merchant);

        eventPublisher.publishEvent(
                new MerchantCreatedEvent(
                        updatedMerchant.getId(),
                        updatedMerchant.getMerchantCode()
                )
        );

        log.info("Merchant updated successfully. Id={}", id);

        return mapper.toResponse(updatedMerchant);
    }

    @Override
    public void deleteMerchant(UUID id) {

        Merchant merchant = findMerchant(id);

        repository.delete(merchant);

        log.info("Merchant deleted successfully. Id={}", id);
    }

    @Override
    public MerchantResponse changeMerchantStatus(UUID id,
                                                 MerchantStatus status) {

        Merchant merchant = findMerchant(id);

        merchant.setStatus(status);

        Merchant updatedMerchant = repository.save(merchant);

        log.info("Merchant status changed to {}. Id={}", status, id);

        return mapper.toResponse(updatedMerchant);
    }

    // -------------------------
    // Private Helper Methods
    // -------------------------

    private Merchant findMerchant(UUID id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new MerchantNotFoundException(id));
    }

    private void validateMerchantCode(String merchantCode) {

        if (repository.existsByMerchantCode(merchantCode)) {
            throw new MerchantAlreadyExistsException(merchantCode);
        }
    }

    private void validateContactEmail(String email) {

        if (email != null &&
                repository.existsByContactEmail(email)) {

            throw new MerchantEmailAlreadyExistsException(email);
        }
    }

    private void validateContactEmailForUpdate(String email,
                                               UUID merchantId) {

        if (email != null &&
                repository.existsByContactEmailAndIdNot(email, merchantId)) {

            throw new MerchantEmailAlreadyExistsException(email);
        }
    }

}