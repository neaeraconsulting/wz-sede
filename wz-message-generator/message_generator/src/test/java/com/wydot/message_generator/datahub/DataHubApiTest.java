package com.wydot.message_generator.datahub;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import com.wydot.message_generator.keycloak.KeycloakProperties;
import com.wydot.message_generator.keycloak.KeycloakTokenStore;
import com.wydot.message_generator.models.datahub.LatLngAndMilepost;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class DataHubApiTest {
    @Test
    void obtainsAndCachesServiceTokenBeforeCallingProtectedEndpoint() {
        DataHubApiProperties properties = new DataHubApiProperties();
        properties.setEndpoint("https://datahub.test/datahub");
        KeycloakProperties keycloakProperties = new KeycloakProperties();
        keycloakProperties.setClientId("client-id");
        keycloakProperties.setClientSecret("client-secret");
        KeycloakTokenStore tokenStore = new KeycloakTokenStore();
        List<URI> requestUris = new ArrayList<>();
        AtomicReference<String> authorization = new AtomicReference<>();

        WebClient.Builder webClientBuilder = WebClient.builder()
                .exchangeFunction(request -> {
                    requestUris.add(request.url());
                    if (request.url().getPath().endsWith("/auth/token-sa")) {
                        return Mono.just(ClientResponse.create(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body("{\"access_token\":\"service-token\",\"expires_in\":300}")
                                .build());
                    }
                    authorization.set(request.headers().getFirst(HttpHeaders.AUTHORIZATION));
                    return Mono.just(ClientResponse.create(HttpStatus.OK)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
                            .body("I-80")
                            .build());
                });
        DataHubApi dataHubApi = new DataHubApi(properties, webClientBuilder, keycloakProperties, tokenStore);

        StepVerifier.create(dataHubApi.getRoadName("ML376I", 0.0, 4.3))
                .expectNext("I-80")
                .verifyComplete();

        assertThat(requestUris).containsExactly(
                URI.create("https://datahub.test/datahub/auth/token-sa"),
                URI.create("https://datahub.test/datahub/gis/road-name?routeId=ML376I&startMeasure=0.0&endMeasure=4.3"));
        assertThat(authorization.get()).isEqualTo("Bearer service-token");
        assertThat(tokenStore.getAccessToken()).isEqualTo("service-token");
        assertThat(tokenStore.isAccessTokenValid()).isTrue();
    }

    @Test
    void addsHttpSchemeToEndpointWithoutOne() {
        DataHubApiProperties properties = new DataHubApiProperties();
        properties.setEndpoint("172.17.0.1:8081/datahub");

        KeycloakTokenStore tokenStore = createValidTokenStore();
        KeycloakProperties keycloakProperties = new KeycloakProperties();

        AtomicReference<URI> requestUri = new AtomicReference<>();
        WebClient.Builder webClientBuilder = WebClient.builder()
                .exchangeFunction(request -> {
                    requestUri.set(request.url());
                    return Mono.just(ClientResponse.create(HttpStatus.OK)
                            .body("I-80")
                            .build());
                });
        DataHubApi dataHubApi = new DataHubApi(properties, webClientBuilder, keycloakProperties, tokenStore);

        StepVerifier.create(dataHubApi.getRoadName("ML376I", 0.0, 4.3))
                .expectNext("I-80")
                .verifyComplete();

        assertThat(requestUri.get()).isEqualTo(URI.create(
                "http://172.17.0.1:8081/datahub/gis/road-name?routeId=ML376I&startMeasure=0.0&endMeasure=4.3"));
    }

    @Test
    void fetchesRouteGeometryWithMeasures() {
        DataHubApiProperties properties = new DataHubApiProperties();
        properties.setEndpoint("http://datahub.test/datahub");

        KeycloakTokenStore tokenStore = createValidTokenStore();
        KeycloakProperties keycloakProperties = new KeycloakProperties();

        AtomicReference<URI> requestUri = new AtomicReference<>();
        WebClient.Builder webClientBuilder = WebClient.builder()
                .exchangeFunction(request -> {
                    requestUri.set(request.url());
                    return Mono.just(ClientResponse.create(HttpStatus.OK)
                            .header("Content-Type", "application/json")
                            .body("[{\"latLng\":{\"latitude\":41.0,\"longitude\":-105.0},\"measure\":320.0},"
                                    + "{\"latLng\":{\"latitude\":41.1,\"longitude\":-105.1},\"measure\":324.0}]")
                            .build());
                });
        DataHubApi dataHubApi = new DataHubApi(properties, webClientBuilder, keycloakProperties, tokenStore);

        StepVerifier.create(dataHubApi.getRouteGeometryWithMeasures("ML80I", 324.0, 320.0))
                .assertNext(points -> {
                    assertThat(points).hasSize(2);
                    LatLngAndMilepost first = points.getFirst();
                    assertThat(first.getLatLng().getLatitude()).isEqualTo(41.0);
                    assertThat(first.getLatLng().getLongitude()).isEqualTo(-105.0);
                    assertThat(first.getMeasure()).isEqualTo(320.0);
                })
                .verifyComplete();

        assertThat(requestUri.get()).isEqualTo(URI.create(
                "http://datahub.test/datahub/gis/route-geometry-with-measures"
                        + "?routeId=ML80I&startMeasure=324.0&endMeasure=320.0"));
    }

    private KeycloakTokenStore createValidTokenStore() {
        KeycloakTokenStore tokenStore = new KeycloakTokenStore();
        tokenStore.setAccessToken("test-token", Instant.now().plusSeconds(300));
        return tokenStore;
    }
}
