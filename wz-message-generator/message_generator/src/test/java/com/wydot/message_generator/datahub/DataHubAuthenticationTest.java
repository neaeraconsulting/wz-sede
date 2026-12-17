package com.wydot.message_generator.datahub;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wydot.message_generator.keycloak.KeycloakProperties;
import com.wydot.message_generator.keycloak.KeycloakTokenStore;
import com.wydot.message_generator.models.keycloak.TokenRefreshRequest;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.reactive.MockClientHttpRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class DataHubAuthenticationTest {
    private static final String DATAHUB_ENDPOINT = "https://datahub.example/datahub";
    private static final String TOKEN_RESPONSE = "{\"access_token\":\"access-token\",\"expires_in\":300}";

    @Test
    void requestsServiceTokenFromDataHubWithJsonCredentials() throws IOException {
        AtomicReference<CapturedRequest> captured = new AtomicReference<>();
        DataHubApi dataHubApi = createApi(capturingBuilder(captured));

        StepVerifier.create(dataHubApi.generateAccessToken())
                .expectNextMatches(response -> "access-token".equals(response.getAccessToken()))
                .verifyComplete();

        assertThat(captured.get().uri())
                .isEqualTo(URI.create("https://datahub.example/datahub/auth/token-sa"));
        assertThat(captured.get().headers().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
        JsonNode body = new ObjectMapper().readTree(captured.get().body());
        assertThat(body.size()).isEqualTo(2);
        assertThat(body.get("client_id").asText()).isEqualTo("client-id");
        assertThat(body.get("client_secret").asText()).isEqualTo("client-secret");
    }

    @Test
    void refreshesTokenThroughDataHubWithOnlyRefreshToken() throws IOException {
        AtomicReference<CapturedRequest> captured = new AtomicReference<>();
        DataHubApi dataHubApi = createApi(capturingBuilder(captured));

        StepVerifier.create(dataHubApi.refreshAccessToken(new TokenRefreshRequest("refresh-token")))
                .expectNextMatches(response -> "access-token".equals(response.getAccessToken()))
                .verifyComplete();

        assertThat(captured.get().uri())
                .isEqualTo(URI.create("https://datahub.example/datahub/auth/refresh"));
        assertThat(captured.get().headers().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
        JsonNode body = new ObjectMapper().readTree(captured.get().body());
        assertThat(body.size()).isEqualTo(1);
        assertThat(body.get("refresh_token").asText()).isEqualTo("refresh-token");
    }

    private DataHubApi createApi(WebClient.Builder webClientBuilder) {
        DataHubApiProperties dataHubApiProperties = new DataHubApiProperties();
        dataHubApiProperties.setEndpoint(DATAHUB_ENDPOINT);

        KeycloakProperties keycloakProperties = new KeycloakProperties();
        keycloakProperties.setClientId("client-id");
        keycloakProperties.setClientSecret("client-secret");

        return new DataHubApi(dataHubApiProperties, webClientBuilder, keycloakProperties, new KeycloakTokenStore());
    }

    private WebClient.Builder capturingBuilder(AtomicReference<CapturedRequest> captured) {
        return WebClient.builder()
                .exchangeFunction(request -> {
                    MockClientHttpRequest mockRequest = new MockClientHttpRequest(
                            HttpMethod.POST, request.url());
                    AtomicReference<String> body = new AtomicReference<>();
                    mockRequest.setWriteHandler(buffers -> DataBufferUtils.join(buffers)
                            .doOnNext(buffer -> {
                                body.set(buffer.toString(StandardCharsets.UTF_8));
                                DataBufferUtils.release(buffer);
                            })
                            .then());
                    return request.writeTo(mockRequest, ExchangeStrategies.withDefaults())
                            .then(Mono.fromSupplier(() -> {
                                HttpHeaders headers = new HttpHeaders();
                                headers.putAll(mockRequest.getHeaders());
                                captured.set(new CapturedRequest(mockRequest.getURI(), headers, body.get()));
                                return ClientResponse.create(HttpStatus.OK)
                                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                        .body(TOKEN_RESPONSE)
                                        .build();
                            }));
                });
    }

    private record CapturedRequest(URI uri, HttpHeaders headers, String body) {
    }
}
