package com.smartbill.merchant.repository;

import com.smartbill.merchant.entity.Merchant;
import com.smartbill.merchant.enums.MerchantStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {

    Optional<Merchant> findByMerchantCode(String merchantCode);

    Optional<Merchant> findByContactEmail(String contactEmail);

    boolean existsByMerchantCode(String merchantCode);

    boolean existsByContactEmail(String contactEmail);

    List<Merchant> findByStatus(MerchantStatus status);

}