package com.smartbill.security.keycloak;

public record KeycloakCredentialRepresentation(

        String type,

        String value,

        boolean temporary

) {
}