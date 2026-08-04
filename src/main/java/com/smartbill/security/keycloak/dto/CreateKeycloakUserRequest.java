package com.smartbill.security.keycloak.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateKeycloakUserRequest(

        @NotBlank
        String username,

        @Email
        String email,

        String firstName,

        String lastName,

        @NotBlank
        String password,

        @NotBlank
        String roleName

) {
}