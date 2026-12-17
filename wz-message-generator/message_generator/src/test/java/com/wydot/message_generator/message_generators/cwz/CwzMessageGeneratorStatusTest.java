package com.wydot.message_generator.message_generators.cwz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.type.LatLng;
import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.accessors.cwz.CwzRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.models.sdx.CosmosIdLink;
import com.wydot.message_generator.models.wz.cwz.CwzFeed;
import com.wydot.message_generator.sdx.SdxApi;
import com.wydot.message_generator.sdx.SdxProperties;
import com.wydot.message_generator.sdx.SdxApiService;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import wyo.dot.protobuf.LineStringGeometry;
import wyo.dot.protobuf.PointArray;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;

class CwzMessageGeneratorStatusTest {
    private DataHubApi dataHubApi;
    private CosmosIdLinkRepository cosmosIdLinkRepository;
    private SdxApiService sdxApi;
    private CwzMessageGenerator generator;

    @BeforeEach
    void setUp() {
        dataHubApi = mock(DataHubApi.class);
        sdxApi = mock(SdxApiService.class);
        cosmosIdLinkRepository = mock(CosmosIdLinkRepository.class);
        generator = new CwzMessageGenerator(
                sdxApi,
                dataHubApi,
                cosmosIdLinkRepository,
                mock(CwzProperties.class, RETURNS_DEEP_STUBS),
                mock(CwzRepository.class),
                new ObjectMapper());
    }

    @Test
    void expiredRoadEventDoesNotGenerateFeedRegardlessOfStatus() {
        RoadEvent roadEvent = RoadEvent.newBuilder()
                .setId(123)
                .setStatus(RoadEvent.RoadEventActiveStatus.ROAD_EVENT_ACTIVE_STATUS_ACTIVE)
                .setEndDate(com.google.protobuf.Timestamp.newBuilder()
                        .setSeconds(Instant.now().minusSeconds(3600).getEpochSecond()))
                .build();

        StepVerifier.create(generator.generateFromRoadEvent(roadEvent, List.of()))
                .verifyComplete();

        verifyNoInteractions(dataHubApi);
    }

    @Test
    void deletesExistingWorkZoneWhenSyncUpdateIsSkippedForExpiredEvent() {
        RoadEvent roadEvent = RoadEvent.newBuilder()
                .setId(123)
                .setEndDate(com.google.protobuf.Timestamp.newBuilder()
                        .setSeconds(Instant.now().minusSeconds(3600).getEpochSecond()))
                .build();
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("cosmos-id", roadEvent.getId()),
                new CosmosIdLink("opposite-cosmos-id", roadEvent.getId(), true));
        when(sdxApi.deleteWorkZone("cosmos-id")).thenReturn(Mono.empty());
        when(sdxApi.deleteWorkZone("opposite-cosmos-id")).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventSyncUpdated(links, roadEvent, List.of()))
                .expectNext(false)
                .verifyComplete();

        verify(sdxApi, times(1)).deleteWorkZone("cosmos-id");
        verify(sdxApi, times(1)).deleteWorkZone("opposite-cosmos-id");
    }

    @Test
    void removesCosmosIdLinkWhenSdxDeleteReturnsNotFound() {
        SdxProperties properties = new SdxProperties();
        properties.setEndpoint("http://sdx.test");
        properties.setAccessToken("test-token");
        SdxApi sdxApiReturningNotFound = new SdxApi(properties,
                WebClient.builder().exchangeFunction(request -> reactor.core.publisher.Mono.just(
                        ClientResponse.create(HttpStatus.NOT_FOUND).build())), new ObjectMapper());
        CwzMessageGenerator generatorWithSdxApi = new CwzMessageGenerator(
                sdxApiReturningNotFound,
                dataHubApi,
                cosmosIdLinkRepository,
                mock(CwzProperties.class, RETURNS_DEEP_STUBS),
                mock(CwzRepository.class),
                new ObjectMapper());
        CosmosIdLink link = new CosmosIdLink("missing-cosmos-id", 123L);

        StepVerifier.create(generatorWithSdxApi.handleRoadEventDeleted(link))
                .verifyComplete();

        verify(cosmosIdLinkRepository).delete("missing-cosmos-id");
    }

    @Test
    void futureRoadEventStillGeneratesFeedRegardlessOfStatus() {
        RoadEvent roadEvent = RoadEvent.newBuilder()
                .setId(456)
                .setStatus(RoadEvent.RoadEventActiveStatus.ROAD_EVENT_ACTIVE_STATUS_INACTIVE)
                .setStartDate(com.google.protobuf.Timestamp.newBuilder()
                        .setSeconds(Instant.now().plusSeconds(3600).getEpochSecond()))
                .setEndDate(com.google.protobuf.Timestamp.newBuilder()
                        .setSeconds(Instant.now().plusSeconds(7200).getEpochSecond()))
                .build();
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .setBeginningMilepost(1.0)
                .setEndingMilepost(2.0)
                .setBaseLayer(RoadSubEvent.BaseLayer.newBuilder())
                .setLineString(LineStringGeometry.newBuilder()
                        .setCoordinates(PointArray.newBuilder()
                                .addCoordinates(LatLng.newBuilder().setLatitude(41.0).setLongitude(-105.0))
                                .addCoordinates(LatLng.newBuilder().setLatitude(41.1).setLongitude(-105.0))))
                .build();

        StepVerifier.create(generator.generateFromRoadEvent(roadEvent, List.of(roadSubEvent)))
                .assertNext((CwzFeed feed) -> assertEquals(1, feed.getFeatures().size()))
                .verifyComplete();
    }
}
