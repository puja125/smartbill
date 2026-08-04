package com.smartbill.merchant.repository;

import com.smartbill.merchant.entity.Merchant;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.enums.MerchantType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {

    boolean existsByMerchantCode(String merchantCode);

    boolean existsByContactEmail(String contactEmail);

    Optional<Merchant> findByMerchantCode(String merchantCode);

    List<Merchant> findByStatus(MerchantStatus status);

    Optional<Merchant> findByKeycloakUserId(String keycloakUserId);

    List<Merchant> findByMerchantType(MerchantType merchantType);

    boolean existsByContactEmailAndIdNot(String contactEmail, UUID id);

    boolean existsByMerchantCodeAndIdNot(String merchantCode, UUID id);



}