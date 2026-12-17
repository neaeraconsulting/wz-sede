package com.wydot.message_generator.datahub;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.time.Instant;

import javax.annotation.Nullable;

import com.fasterxml.jackson.databind.JsonNode;
import com.wydot.message_generator.keycloak.KeycloakProperties;
import com.wydot.message_generator.keycloak.KeycloakTokenStore;
import com.wydot.message_generator.models.keycloak.TokenPostResponse;
import com.wydot.message_generator.models.keycloak.TokenRefreshRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import com.wydot.message_generator.models.data_sources.DataFeedSourceSummary;
import com.wydot.message_generator.models.datahub.LatLngAndMilepost;
import com.google.type.LatLng;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class DataHubApi {
    private final WebClient webClient;
    private final String clientId;
    private final String clientSecret;
    private final KeycloakTokenStore tokenStore;

    public DataHubApi(DataHubApiProperties properties, WebClient.Builder webClientBuilder,
            KeycloakProperties keycloakProperties, KeycloakTokenStore tokenStore) {
        String endpoint = properties.getEndpointWithScheme();
        URI endpointUri = URI.create(endpoint);
        log.info("Configured DataHub endpoint: scheme={}, host={}, port={}, path={}",
                endpointUri.getScheme(), endpointUri.getHost(), endpointUri.getPort(), endpointUri.getRawPath());
        this.webClient = webClientBuilder.baseUrl(endpoint).build();
        this.clientId = keycloakProperties.getClientId();
        this.clientSecret = keycloakProperties.getClientSecret();
        this.tokenStore = tokenStore;
    }

    public Mono<TokenPostResponse> generateAccessToken() {
        return webClient.post()
                .uri("/auth/token-sa")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "client_id", clientId,
                        "client_secret", clientSecret))
                .exchangeToMono(response -> switch (response.statusCode()) {
                    case HttpStatus.OK -> response.bodyToMono(TokenPostResponse.class);
                    default -> {
                        log.warn("Received non-success DataHub token response: {}", response.statusCode());
                        yield response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                        String.format("DataHub returned error: %s", body))));
                    }
                });
    }

    public Mono<TokenPostResponse> refreshAccessToken(TokenRefreshRequest request) {
        return webClient.post()
                .uri("/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("refresh_token", request.getRefreshToken()))
                .exchangeToMono(response -> switch (response.statusCode()) {
                    case HttpStatus.OK -> response.bodyToMono(TokenPostResponse.class);
                    default -> {
                        log.warn("Received non-success DataHub refresh response: {}", response.statusCode());
                        yield response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                        String.format("DataHub returned error: %s", body))));
                    }
                });
    }

    private Mono<KeycloakTokenStore> getTokenStore() {
        if (tokenStore.isAccessTokenValid()) {
            return Mono.just(tokenStore);
        }
        return generateAccessToken()
                .map(accessToken -> {
                    tokenStore.setAccessToken(accessToken.getAccessToken(),
                            Instant.now().plusSeconds(accessToken.getExpiresIn()));
                    return tokenStore;
                });
    }

    public Mono<DataFeedSourceSummary[]> getDataFeedSourceSummaries() {
        return getTokenStore()
                .flatMap(accessToken -> webClient.get()
                        .uri("/message-generator/data-source-summaries")
                        .headers(headers -> {
                            headers.setBearerAuth(accessToken.getAccessToken());
                        })
                        .exchangeToMono(response -> {
                            if (response.statusCode().is2xxSuccessful()) {
                                return response
                                        .bodyToMono(DataFeedSourceSummary[].class);
                            } else {
                                return response.bodyToMono(String.class)
                                        .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                                String.format("Failed to get data feed summaries: %s", body))));
                            }
                        }));
    }

    public Mono<Long[]> startRoadEventSync(@Nullable Long roadEventId) {
        return getTokenStore()
                .flatMap(accessToken -> webClient.post()
                        .uri(uriBuilder -> {
                            uriBuilder.path("/kafka/message_generator_sync");
                            if (roadEventId != null) {
                                uriBuilder.queryParam("road_event_id", roadEventId);
                            }
                            return uriBuilder.build();
                        })
                        .headers(headers -> {
                            headers.setBearerAuth(accessToken.getAccessToken());
                        })
                        .exchangeToMono(response -> {
                            if (response.statusCode().is2xxSuccessful()) {
                                return response
                                        .bodyToMono(Long[].class);
                            } else {
                                return response.bodyToMono(String.class)
                                        .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                                String.format("Failed to start road event sync: %s", body))));
                            }
                        }));
    }

    public Mono<Long[]> getExpiredRoadEvents(List<Long> roadEventIds) {
        return getTokenStore()
                .flatMap(accessToken -> webClient.post()
                        .uri("/road-events/expired")
                        .headers(headers -> {
                            headers.setBearerAuth(accessToken.getAccessToken());
                            headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                        })
                        .bodyValue(roadEventIds)
                        .exchangeToMono(response -> {
                            if (response.statusCode().is2xxSuccessful()) {
                                return response.bodyToMono(Long[].class);
                            } else {
                                return response.bodyToMono(String.class)
                                        .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                                String.format("Failed to get expired road events: %s", body))));
                            }
                        }));
    }

    public Mono<String> getRoadName(String routeId, double startMeasure, double endMeasure) {
        return getTokenStore()
                .flatMap(accessToken -> webClient.get()
                        .uri(uriBuilder -> uriBuilder.path("/gis/road-name")
                                .queryParam("routeId", routeId)
                                .queryParam("startMeasure", startMeasure)
                                .queryParam("endMeasure", endMeasure)
                                .build())
                        .headers(headers -> {
                            headers.setBearerAuth(accessToken.getAccessToken());
                            headers.setAccept(List.of(MediaType.TEXT_PLAIN));
                        })
                        .exchangeToMono(response -> {
                            if (response.statusCode().is2xxSuccessful()) {
                                return response.bodyToMono(String.class)
                                        .map(String::trim)
                                        .filter(roadName -> !roadName.isEmpty())
                                        .switchIfEmpty(Mono.error(
                                                new IllegalStateException("DataHub returned an empty road name")));
                            } else {
                                return response.bodyToMono(String.class)
                                        .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                                String.format("Failed to get road name for route %s: %s", routeId,
                                                        body))));
                            }
                        }));
    }

    public Mono<List<LatLngAndMilepost>> getRouteGeometryWithMeasures(
            String routeId, double startMeasure, double endMeasure) {
        return getTokenStore()
                .flatMap(accessToken -> webClient.get()
                        .uri(uriBuilder -> uriBuilder.path("/gis/route-geometry-with-measures")
                                .queryParam("routeId", routeId)
                                .queryParam("startMeasure", startMeasure)
                                .queryParam("endMeasure", endMeasure)
                                .build())
                        .headers(headers -> {
                            headers.setBearerAuth(accessToken.getAccessToken());
                            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
                        })
                        .exchangeToMono(response -> {
                            if (response.statusCode().is2xxSuccessful()) {
                                return response.bodyToMono(JsonNode.class)
                                        .switchIfEmpty(Mono.error(new IllegalStateException(
                                                "DataHub returned an empty route geometry")))
                                        .map(this::parseRouteGeometry);
                            } else {
                                return response.bodyToMono(String.class)
                                        .flatMap(body -> Mono.error(new ResponseStatusException(response.statusCode(),
                                                String.format("Failed to get route geometry for route %s: %s",
                                                        routeId, body))));
                            }
                        }));
    }

    private List<LatLngAndMilepost> parseRouteGeometry(JsonNode response) {
        if (!response.isArray()) {
            throw new IllegalStateException("DataHub returned route geometry in an unexpected format");
        }

        List<LatLngAndMilepost> points = new java.util.ArrayList<>();
        for (JsonNode point : response) {
            JsonNode latLng = point.get("latLng");
            JsonNode latitude = latLng == null ? null : latLng.get("latitude");
            JsonNode longitude = latLng == null ? null : latLng.get("longitude");
            JsonNode measure = point.get("measure");
            if (latitude == null || !latitude.isNumber()
                    || longitude == null || !longitude.isNumber()
                    || measure == null || !measure.isNumber()) {
                throw new IllegalStateException("DataHub returned an invalid route geometry point");
            }

            LatLng coordinates = LatLng.newBuilder()
                    .setLatitude(latitude.asDouble())
                    .setLongitude(longitude.asDouble())
                    .build();
            points.add(new LatLngAndMilepost(coordinates, measure.asDouble()));
        }
        return List.copyOf(points);
    }
}
