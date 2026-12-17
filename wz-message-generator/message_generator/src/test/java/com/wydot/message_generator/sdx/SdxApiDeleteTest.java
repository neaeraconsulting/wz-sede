package com.wydot.message_generator.sdx;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import reactor.test.StepVerifier;

class SdxApiDeleteTest {
    @Test
    void treatsNotFoundAsAlreadyDeleted() {
        SdxApi api = createApi(HttpStatus.NOT_FOUND);

        StepVerifier.create(api.deleteWorkZone("record-1"))
                .verifyComplete();
    }

    @Test
    void propagatesDeleteErrorsOtherThanNotFound() {
        SdxApi api = createApi(HttpStatus.INTERNAL_SERVER_ERROR);

        StepVerifier.create(api.deleteWorkZone("record-1"))
                .expectError(WebClientResponseException.class)
                .verify();
    }

    private SdxApi createApi(HttpStatus status) {
        SdxProperties properties = new SdxProperties();
        properties.setEndpoint("http://sdx.test");
        properties.setAccessToken("test-token");

        WebClient.Builder webClientBuilder = WebClient.builder()
                .exchangeFunction(request -> {
                    assertThat(request.url().getPath()).isEqualTo("/api/wz/record-1");
                    return reactor.core.publisher.Mono.just(
                            ClientResponse.create(status).body("response body").build());
                });
        return new SdxApi(properties, webClientBuilder, new ObjectMapper());
    }
}
