package com.smartbill.security.keycloak.dto;

public interface KeycloakAdminService {

    String getAdminAccessToken();

    String createUser(CreateKeycloakUserRequest request);

    void setPassword(String userId, String password);

    void assignRealmRole(String userId, String roleName);

}
