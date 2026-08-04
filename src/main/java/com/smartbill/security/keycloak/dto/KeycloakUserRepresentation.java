package com.smartbill.security.keycloak.dto;

public record KeycloakUserRepresentation(

        String username,

        String email,

        String firstName,

        String lastName,

        boolean enabled,

        boolean emailVerified

) {
}
