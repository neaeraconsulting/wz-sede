package com.wydot.message_generator.sdx;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.wydot.message_generator.models.wz.cwz.CwzFeed;

import reactor.core.publisher.Mono;

@Component
@ConditionalOnProperty(name = "sdx.enabled", havingValue = "true", matchIfMissing = false)
public class SdxApi implements SdxApiService {
    private final String accessToken;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public SdxApi(SdxProperties sdxProperties, WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.accessToken = sdxProperties.getAccessToken();
        this.webClient = webClientBuilder.baseUrl(sdxProperties.getEndpoint()).build();
        this.objectMapper = objectMapper;
    }

    public Mono<CwzFeed> getWorkZoneFeed() {
        return webClient.get()
                .header("apikey", accessToken)
                .retrieve()
                .bodyToMono(CwzFeed.class);
    }

    public Mono<String> depositWorkZone(CwzFeed workZoneFeed) {
        return webClient.post()
                .uri("/api/wz/post-individual-message")
                .header("apikey", accessToken)
                .bodyValue(workZoneFeed)
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(String.class).map(this::processRecordId);
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new RuntimeException(
                                        "Failed to deposit CWZ Feed: " + body)));
                    }
                });
    }

    public Mono<Void> updateWorkZone(String recordId, CwzFeed workZoneFeed) {
        return webClient.put()
                .uri("/api/wz/{recordId}", processRecordId(recordId))
                .header("apikey", accessToken)
                .bodyValue(workZoneFeed)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> deleteWorkZone(String recordId) {
        return webClient.delete()
                .uri("/api/wz/{recordId}", processRecordId(recordId))
                .header("apikey", accessToken)
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.empty())
                .bodyToMono(Void.class);
    }

    public String processRecordId(String recordId) {
        String normalizedRecordId = recordId.trim();
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                JsonNode response = objectMapper.readTree(normalizedRecordId);
                if (response == null) {
                    break;
                }
                if (response.isObject()) {
                    JsonNode id = response.get("id");
                    if (id == null || !id.isTextual() || id.asText().isBlank()) {
                        throw new IllegalArgumentException("SDX response does not contain a valid record ID");
                    }
                    return id.asText();
                }
                if (response.isTextual()) {
                    normalizedRecordId = response.asText().trim();
                    continue;
                }
                throw new IllegalArgumentException("SDX response does not contain a valid record ID");
            } catch (JsonProcessingException e) {
                if (normalizedRecordId.startsWith("{") || normalizedRecordId.startsWith("[")) {
                    throw new IllegalArgumentException("Failed to parse SDX record ID response", e);
                }
                return normalizedRecordId;
            }
        }
        throw new IllegalArgumentException("SDX response does not contain a valid record ID");
    }
}
