package com.smartbill.merchant.entity;

import com.smartbill.common.BaseEntity;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.enums.MerchantType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "merchant",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_merchant_code", columnNames = "merchant_code"),
                @UniqueConstraint(name = "uk_contact_email", columnNames = "contact_email"),
                @UniqueConstraint(name = "uk_merchant_keycloak_user_id",
                        columnNames = "keycloak_user_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Merchant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "merchant_code", nullable = false, length = 100)
    private String merchantCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "merchant_type", nullable = false, length = 50)
    private MerchantType merchantType;

    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "keycloak_user_id", length = 100, unique = true)
    private String keycloakUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MerchantStatus status = MerchantStatus.ACTIVE;

    @Embedded
    private Address address;
}