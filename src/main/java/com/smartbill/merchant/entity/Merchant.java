package com.smartbill.merchant.entity;

import com.smartbill.common.BaseEntity;
import com.smartbill.common.entity.Address;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.enums.MerchantType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "merchant")
public class Merchant extends BaseEntity {

    @Column(name = "merchant_code", nullable = false, unique = true, length = 30)
    private String merchantCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "merchant_type", nullable = false)
    private MerchantType merchantType;

    @Column(name = "contact_person", nullable = false, length = 100)
    private String contactPerson;

    @Column(name = "contact_email", nullable = false, unique = true)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MerchantStatus status;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "addressLine1",
                    column = @Column(name = "address_line1")),
            @AttributeOverride(name = "addressLine2",
                    column = @Column(name = "address_line2")),
            @AttributeOverride(name = "city",
                    column = @Column(name = "city")),
            @AttributeOverride(name = "state",
                    column = @Column(name = "state")),
            @AttributeOverride(name = "country",
                    column = @Column(name = "country")),
            @AttributeOverride(name = "postalCode",
                    column = @Column(name = "postal_code"))
    })
    private Address address;
}