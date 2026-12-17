package com.wydot.wz_datahub.api.mobile_app;

import lombok.Data;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "mobile-app")
@Data
public class MobileAppProperties {
    private String mapboxAccessToken;
}
