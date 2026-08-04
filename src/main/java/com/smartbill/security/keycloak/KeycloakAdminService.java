package com.smartbill.security.keycloak;

import com.smartbill.security.keycloak.dto.CreateKeycloakUserRequest;

public interface KeycloakAdminService {

    String getAdminAccessToken();

    String createUser(CreateKeycloakUserRequest request);

    void setPassword(String userId, String password);

    void assignRealmRole(String userId, String roleName);

    String provisionUser(CreateKeycloakUserRequest request);

    void deleteUser(String userId);
}