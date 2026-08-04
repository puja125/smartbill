package com.smartbill.security.keycloak.dto;

public record KeycloakCredentialRepresentation(

        String type,

        String value,

        boolean temporary

) {
}