package com.wydot.message_generator.keycloak;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.boot.env.YamlPropertySourceLoader;

class KeycloakConfigurationTest {
    @Test
    void devProfileUsesConfiguredEndpointForKeycloakAndSecurityUrls() throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource(
                "deployment", Map.of("KEYCLOAK_ENDPOINT", "https://wzam.wyoroad.info/dev")));
        environment.getPropertySources().addLast(
                new YamlPropertySourceLoader().load(
                        "application-dev", new ClassPathResource("application-dev.yaml")).get(0));

        assertThat(environment.getProperty("keycloak.endpoint"))
                .isEqualTo("https://wzam.wyoroad.info/dev");
        assertThat(environment.getProperty("spring.security.oauth2.client.provider.keycloak.issuer-uri"))
                .isEqualTo("https://wzam.wyoroad.info/dev/realms/wzam");
        assertThat(environment.getProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri"))
                .isEqualTo("https://wzam.wyoroad.info/dev/realms/wzam");
        assertThat(environment.getProperty("spring.security.oauth2.resourceserver.jwt.jwk-set-uri"))
                .isEqualTo("https://wzam.wyoroad.info/dev/realms/wzam/protocol/openid-connect/certs");
    }

    @Test
    void devProfileKeepsLocalEndpointAsDefault() throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().remove("systemEnvironment");
        environment.getPropertySources().remove("systemProperties");
        environment.getPropertySources().addLast(
                new YamlPropertySourceLoader().load(
                        "application-dev", new ClassPathResource("application-dev.yaml")).get(0));

        assertThat(environment.getProperty("keycloak.endpoint"))
                .isEqualTo("http://172.26.97.25:8084");
    }
}
