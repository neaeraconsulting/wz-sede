package com.wydot.message_generator.sdx;

import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for SDX API services.
 * 
 * Conditional components create either the active SdxApi implementation
 * (when sdx.enabled=true) or the logging mock implementation (when
 * sdx.enabled=false or missing).
 * 
 * Usage in application.yaml:
 * 
 * # To enable SDX API
 * sdx:
 * enabled: true
 * endpoint: "https://your-sdx-endpoint.com"
 * access-token: "your-access-token"
 * 
 * # To disable SDX API (uses no-op implementation)
 * sdx:
 * enabled: false
 */
@Configuration
public class SdxApiConfiguration {
    // Bean creation is handled by @ConditionalOnProperty annotations on the implementations.
}