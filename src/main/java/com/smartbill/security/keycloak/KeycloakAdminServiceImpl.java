package com.smartbill.security.keycloak;

import com.smartbill.config.KeycloakProperties;
import com.smartbill.security.keycloak.dto.CreateKeycloakUserRequest;
import com.smartbill.security.keycloak.dto.KeycloakCredentialRepresentation;
import com.smartbill.security.keycloak.dto.KeycloakRealmRoleRepresentation;
import com.smartbill.security.keycloak.dto.KeycloakTokenResponse;
import com.smartbill.security.keycloak.dto.KeycloakUserRepresentation;
import com.smartbill.security.keycloak.exception.KeycloakProvisioningException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakAdminServiceImpl implements KeycloakAdminService {

    private static final String PASSWORD_CREDENTIAL_TYPE = "password";

    private final RestClient keycloakRestClient;
    private final KeycloakProperties properties;

    @Override
    public String getAdminAccessToken() {

        MultiValueMap<String, String> formData =
                new LinkedMultiValueMap<>();

        formData.add(
                "grant_type",
                "client_credentials"
        );

        formData.add(
                "client_id",
                properties.getAdmin().getClientId()
        );

        formData.add(
                "client_secret",
                properties.getAdmin().getClientSecret()
        );

        try {
            KeycloakTokenResponse response = keycloakRestClient
                    .post()
                    .uri(
                            "/realms/{realm}/protocol/openid-connect/token",
                            properties.getRealm()
                    )
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve()
                    .body(KeycloakTokenResponse.class);

            if (response == null ||
                    response.accessToken() == null ||
                    response.accessToken().isBlank()) {

                throw new KeycloakProvisioningException(
                        "Keycloak did not return an admin access token."
                );
            }

            return response.accessToken();

        } catch (RestClientResponseException ex) {
            throw buildKeycloakException(
                    "Unable to obtain Keycloak admin access token",
                    ex
            );
        }
    }

    @Override
    public String createUser(CreateKeycloakUserRequest request) {

        String adminToken = getAdminAccessToken();

        KeycloakUserRepresentation user =
                new KeycloakUserRepresentation(
                        request.username(),
                        request.email(),
                        request.firstName(),
                        request.lastName(),
                        true,
                        false
                );

        try {
            ResponseEntity<Void> response = keycloakRestClient
                    .post()
                    .uri(
                            "/admin/realms/{realm}/users",
                            properties.getRealm()
                    )
                    .headers(headers ->
                            headers.setBearerAuth(adminToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();

            URI location = response.getHeaders().getLocation();

            if (location == null) {
                throw new KeycloakProvisioningException(
                        "Keycloak created the user but did not return its location."
                );
            }

            String userId = extractUserId(location);

            log.info(
                    "Keycloak user created successfully. username={}, userId={}",
                    request.username(),
                    userId
            );

            return userId;

        } catch (RestClientResponseException ex) {
            throw buildKeycloakException(
                    "Unable to create Keycloak user: " +
                            request.username(),
                    ex
            );
        }
    }

    @Override
    public void setPassword(String userId, String password) {

        String adminToken = getAdminAccessToken();

        KeycloakCredentialRepresentation credential =
                new KeycloakCredentialRepresentation(
                        PASSWORD_CREDENTIAL_TYPE,
                        password,
                        false
                );

        try {
            keycloakRestClient
                    .put()
                    .uri(
                            "/admin/realms/{realm}/users/{userId}/reset-password",
                            properties.getRealm(),
                            userId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(adminToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(credential)
                    .retrieve()
                    .toBodilessEntity();

            log.info(
                    "Password configured for Keycloak user. userId={}",
                    userId
            );

        } catch (RestClientResponseException ex) {
            throw buildKeycloakException(
                    "Unable to configure Keycloak password for user " +
                            userId,
                    ex
            );
        }
    }

    @Override
    public void assignRealmRole(
            String userId,
            String roleName) {

        String adminToken = getAdminAccessToken();

        try {
            KeycloakRealmRoleRepresentation role =
                    keycloakRestClient
                            .get()
                            .uri(
                                    "/admin/realms/{realm}/roles/{roleName}",
                                    properties.getRealm(),
                                    roleName
                            )
                            .headers(headers ->
                                    headers.setBearerAuth(adminToken))
                            .retrieve()
                            .body(KeycloakRealmRoleRepresentation.class);

            if (role == null ||
                    role.id() == null ||
                    role.name() == null) {

                throw new KeycloakProvisioningException(
                        "Keycloak realm role was not found: " +
                                roleName
                );
            }

            keycloakRestClient
                    .post()
                    .uri(
                            "/admin/realms/{realm}/users/{userId}" +
                                    "/role-mappings/realm",
                            properties.getRealm(),
                            userId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(adminToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(role))
                    .retrieve()
                    .toBodilessEntity();

            log.info(
                    "Keycloak realm role assigned. userId={}, role={}",
                    userId,
                    roleName
            );

        } catch (RestClientResponseException ex) {
            throw buildKeycloakException(
                    "Unable to assign Keycloak role " +
                            roleName +
                            " to user " +
                            userId,
                    ex
            );
        }
    }

    @Override
    public String provisionUser(
            CreateKeycloakUserRequest request) {

        String userId = createUser(request);

        try {
            setPassword(userId, request.password());

            assignRealmRole(
                    userId,
                    request.roleName()
            );

            return userId;

        } catch (RuntimeException ex) {

            log.warn(
                    "Keycloak provisioning failed after creating user. " +
                            "Attempting compensation. userId={}",
                    userId
            );

            try {
                deleteUser(userId);
            } catch (RuntimeException compensationException) {
                ex.addSuppressed(compensationException);

                log.error(
                        "Failed to compensate Keycloak user creation. " +
                                "Manual cleanup may be required. userId={}",
                        userId,
                        compensationException
                );
            }

            throw ex;
        }
    }

    @Override
    public void deleteUser(String userId) {

        String adminToken = getAdminAccessToken();

        try {
            keycloakRestClient
                    .delete()
                    .uri(
                            "/admin/realms/{realm}/users/{userId}",
                            properties.getRealm(),
                            userId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(adminToken))
                    .retrieve()
                    .toBodilessEntity();

            log.info(
                    "Keycloak user deleted. userId={}",
                    userId
            );

        } catch (RestClientResponseException ex) {
            throw buildKeycloakException(
                    "Unable to delete Keycloak user " + userId,
                    ex
            );
        }
    }

    private String extractUserId(URI location) {

        String path = location.getPath();

        int separatorIndex = path.lastIndexOf('/');

        if (separatorIndex < 0 ||
                separatorIndex == path.length() - 1) {

            throw new KeycloakProvisioningException(
                    "Unable to extract Keycloak user ID from location: " +
                            location
            );
        }

        return path.substring(separatorIndex + 1);
    }

    private KeycloakProvisioningException buildKeycloakException(
            String message,
            RestClientResponseException ex) {

        String responseBody = ex.getResponseBodyAsString();

        log.error(
                "{}. status={}, response={}",
                message,
                ex.getStatusCode(),
                responseBody
        );

        return new KeycloakProvisioningException(
                message +
                        ". Keycloak status: " +
                        ex.getStatusCode(),
                ex
        );
    }
}