package com.wydot.message_generator.datahub;

import lombok.Data;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "datahub-api")
@Data
public class DataHubApiProperties {
    private String endpoint;

    public String getEndpointWithScheme() {
        String trimmedEndpoint = endpoint.trim();
        if (trimmedEndpoint.regionMatches(true, 0, "http://", 0, "http://".length())
                || trimmedEndpoint.regionMatches(true, 0, "https://", 0, "https://".length())) {
            return trimmedEndpoint;
        }
        return "http://" + trimmedEndpoint;
    }
}