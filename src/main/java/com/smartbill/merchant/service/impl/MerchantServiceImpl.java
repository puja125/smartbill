package com.smartbill.merchant.service.impl;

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
import com.smartbill.merchant.service.MerchantService;
import com.smartbill.security.keycloak.KeycloakAdminService;
import com.smartbill.security.keycloak.dto.CreateKeycloakUserRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MerchantServiceImpl implements MerchantService {

    private static final String MERCHANT_ADMIN_ROLE = "MERCHANT_ADMIN";

    private final MerchantRepository repository;
    private final MerchantMapper mapper;
    private final KeycloakAdminService keycloakAdminService;

    @Override
    public MerchantResponse createMerchant(
            CreateMerchantRequest request) {

        log.info(
                "Creating merchant with code {} and username {}",
                request.merchantCode(),
                request.username()
        );

        validateMerchantCode(request.merchantCode());
        validateContactEmail(request.contactEmail());

        String keycloakUserId = provisionMerchantIdentity(request);

        try {
            Merchant merchant = mapper.toEntity(request);
            merchant.setKeycloakUserId(keycloakUserId);

            Merchant savedMerchant = repository.saveAndFlush(merchant);

            log.info(
                    "Merchant created successfully. merchantId={}, " +
                            "keycloakUserId={}",
                    savedMerchant.getId(),
                    keycloakUserId
            );

            return mapper.toResponse(savedMerchant);

        } catch (DataAccessException ex) {
            compensateKeycloakUserCreation(keycloakUserId, ex);
            throw ex;
        } catch (RuntimeException ex) {
            compensateKeycloakUserCreation(keycloakUserId, ex);
            throw ex;
        }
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
    public MerchantResponse updateMerchant(
            UUID id,
            UpdateMerchantRequest request) {

        Merchant merchant = findMerchant(id);

        validateContactEmailForUpdate(
                request.contactEmail(),
                id
        );

        mapper.updateEntity(request, merchant);

        Merchant updatedMerchant = repository.save(merchant);

        log.info("Merchant updated successfully. Id={}", id);

        return mapper.toResponse(updatedMerchant);
    }

    @Override
    public void deleteMerchant(UUID id) {

        Merchant merchant = findMerchant(id);

        /*
         * For now, deleting the business record does not delete the
         * Keycloak user automatically.
         *
         * We will decide whether merchant deletion means:
         * 1. hard-delete both records, or
         * 2. deactivate the merchant and disable the Keycloak user.
         *
         * For billing applications, deactivation is generally safer.
         */
        repository.delete(merchant);

        log.info("Merchant deleted successfully. Id={}", id);
    }

    @Override
    public MerchantResponse changeMerchantStatus(
            UUID id,
            MerchantStatus status) {

        Merchant merchant = findMerchant(id);

        merchant.setStatus(status);

        Merchant updatedMerchant = repository.save(merchant);

        log.info(
                "Merchant status changed to {}. Id={}",
                status,
                id
        );

        return mapper.toResponse(updatedMerchant);
    }

    private String provisionMerchantIdentity(
            CreateMerchantRequest request) {

        CreateKeycloakUserRequest keycloakRequest =
                new CreateKeycloakUserRequest(
                        request.username(),
                        request.contactEmail(),
                        extractFirstName(request.contactPerson()),
                        extractLastName(request.contactPerson()),
                        request.password(),
                        MERCHANT_ADMIN_ROLE
                );

        return keycloakAdminService.provisionUser(keycloakRequest);
    }

    private void compensateKeycloakUserCreation(
            String keycloakUserId,
            RuntimeException originalException) {

        log.warn(
                "Merchant database creation failed. " +
                        "Deleting provisioned Keycloak user. " +
                        "keycloakUserId={}",
                keycloakUserId
        );

        try {
            keycloakAdminService.deleteUser(keycloakUserId);
        } catch (RuntimeException compensationException) {
            originalException.addSuppressed(compensationException);

            log.error(
                    "Unable to delete provisioned Keycloak user. " +
                            "Manual cleanup is required. " +
                            "keycloakUserId={}",
                    keycloakUserId,
                    compensationException
            );
        }
    }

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

    private void validateContactEmailForUpdate(
            String email,
            UUID merchantId) {

        if (email != null &&
                repository.existsByContactEmailAndIdNot(
                        email,
                        merchantId
                )) {

            throw new MerchantEmailAlreadyExistsException(email);
        }
    }

    private String extractFirstName(String contactPerson) {

        if (contactPerson == null ||
                contactPerson.isBlank()) {
            return null;
        }

        String[] names = contactPerson.trim().split("\\s+", 2);

        return names[0];
    }

    private String extractLastName(String contactPerson) {

        if (contactPerson == null ||
                contactPerson.isBlank()) {
            return null;
        }

        String[] names = contactPerson.trim().split("\\s+", 2);

        return names.length > 1 ? names[1] : null;
    }
}