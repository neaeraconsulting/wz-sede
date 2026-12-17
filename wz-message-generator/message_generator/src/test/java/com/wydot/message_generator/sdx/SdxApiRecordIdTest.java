package com.wydot.message_generator.sdx;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wydot.message_generator.models.wz.cwz.CwzFeed;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class SdxApiRecordIdTest {
    @Test
    void extractsIdFromJsonDepositResponseWithWhitespace() {
        SdxApi api = createApi(request -> {
            assertThat(request.method()).isEqualTo(HttpMethod.POST);
            assertThat(request.url().getPath()).isEqualTo("/api/wz/post-individual-message");
            return Mono.just(ClientResponse.create(HttpStatus.OK)
                    .body("{ \"id\" : \"record-123\" }")
                    .build());
        });

        StepVerifier.create(api.depositWorkZone(emptyFeed()))
                .expectNext("record-123")
                .verifyComplete();
    }

    @Test
    void normalizesLegacyJsonRecordIdBeforeUpdating() {
        SdxApi api = createApi(request -> {
            assertThat(request.method()).isEqualTo(HttpMethod.PUT);
            assertThat(request.url().getPath()).isEqualTo("/api/wz/record-123");
            return Mono.just(ClientResponse.create(HttpStatus.NO_CONTENT).build());
        });

        StepVerifier.create(api.updateWorkZone("{\"id\":\"record-123\"}", emptyFeed()))
                .verifyComplete();
    }

    private CwzFeed emptyFeed() {
        return CwzFeed.builder().features(List.of()).build();
    }

    private SdxApi createApi(ExchangeFunction exchangeFunction) {
        SdxProperties properties = new SdxProperties();
        properties.setEndpoint("https://sdx.test");
        properties.setAccessToken("test-token");
        return new SdxApi(properties, WebClient.builder().exchangeFunction(exchangeFunction), new ObjectMapper());
    }
}
