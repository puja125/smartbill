package com.smartbill.common.config;

import com.smartbill.config.KeycloakProperties;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient keycloakRestClient(
            RestClient.Builder builder,
            KeycloakProperties properties) {

        return builder
                .baseUrl(properties.getServerUrl())
                .build();
    }
}