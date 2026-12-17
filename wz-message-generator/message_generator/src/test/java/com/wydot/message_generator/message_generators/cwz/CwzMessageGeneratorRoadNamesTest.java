package com.wydot.message_generator.message_generators.cwz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wydot.message_generator.accessors.cwz.CwzRepository;
import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.sdx.SdxApiService;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import wyo.dot.protobuf.RoadSubEvent;

class CwzMessageGeneratorRoadNamesTest {
    private DataHubApi dataHubApi;
    private CwzMessageGenerator generator;

    @BeforeEach
    void setUp() {
        dataHubApi = mock(DataHubApi.class);
        generator = new CwzMessageGenerator(
                mock(SdxApiService.class),
                dataHubApi,
                mock(CosmosIdLinkRepository.class),
                mock(CwzProperties.class, org.mockito.Mockito.RETURNS_DEEP_STUBS),
                mock(CwzRepository.class),
                new ObjectMapper());
    }

    @Test
    void replacesInternalRouteIdsUsingTheSubeventMeasures() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .addRoadNames("ML80D")
                .addRoadNames("Lincoln Highway")
                .setRouteId("RMML46D")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("ML80D", 320.0, 324.0)).thenReturn(Mono.just("Wyoming 80"));
        when(dataHubApi.getRoadName("RMML46D", 320.0, 324.0)).thenReturn(Mono.just("Wyoming 46"));

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("Wyoming 80", "Lincoln Highway", "Wyoming 46"))
                .verifyComplete();

        verify(dataHubApi).getRoadName("ML80D", 320.0, 324.0);
        verify(dataHubApi).getRoadName("RMML46D", 320.0, 324.0);
    }

    @Test
    void leavesNonWydotRoadNamesUnchangedWithoutLookup() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .addRoadNames("US 30")
                .setRouteId("US30")
                .setBeginningMilepost(2.0)
                .setEndingMilepost(3.0)
                .build();

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("US 30", "US30"))
                .verifyComplete();

        org.mockito.Mockito.verifyNoInteractions(dataHubApi);
    }

    @Test
    void removesDuplicateWhenResolvedRouteMatchesPrespecifiedRoadName() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .addRoadNames("Wyoming 80")
                .setRouteId("ML80D")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("ML80D", 320.0, 324.0)).thenReturn(Mono.just("Wyoming 80"));

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("Wyoming 80"))
                .verifyComplete();

        verify(dataHubApi).getRoadName("ML80D", 320.0, 324.0);
    }

    @Test
    void removesRoadNamesThatDifferOnlyByCase() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .addRoadNames("Wyoming 80")
                .addRoadNames("WYOMING 80")
                .setRouteId("ML80D")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("ML80D", 320.0, 324.0)).thenReturn(Mono.just("wyoming 80"));

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("Wyoming 80"))
                .verifyComplete();
    }

    @Test
    void continuesWhenOneRoadNameLookupFails() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .addRoadNames("ML80D")
                .setRouteId("RMML46D")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("ML80D", 320.0, 324.0))
                .thenReturn(Mono.error(new IllegalStateException("DataHub unavailable")));
        when(dataHubApi.getRoadName("RMML46D", 320.0, 324.0)).thenReturn(Mono.just("Wyoming 46"));

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("ML80D", "Wyoming 46"))
                .verifyComplete();
    }

    @Test
    void continuesWhenRoadNameLookupReturnsNoName() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .setRouteId("ML80D")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("ML80D", 320.0, 324.0)).thenReturn(Mono.empty());

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("ML80D"))
                .verifyComplete();
    }

    @Test
    void retriesRoadNameLookupWithoutRmPrefixWhenInitialLookupFails() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .setRouteId("RMML80I")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("RMML80I", 320.0, 324.0))
                .thenReturn(Mono.error(new IllegalStateException("DataHub route not found")));
        when(dataHubApi.getRoadName("ML80I", 320.0, 324.0)).thenReturn(Mono.just("Wyoming 80"));

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("Wyoming 80"))
                .verifyComplete();

        verify(dataHubApi).getRoadName("RMML80I", 320.0, 324.0);
        verify(dataHubApi).getRoadName("ML80I", 320.0, 324.0);
    }

    @Test
    void retriesRoadNameLookupWithoutRmPrefixWhenInitialLookupReturnsNoName() {
        RoadSubEvent roadSubEvent = RoadSubEvent.newBuilder()
                .setRouteId("RMML80I")
                .setBeginningMilepost(320.0)
                .setEndingMilepost(324.0)
                .build();
        when(dataHubApi.getRoadName("RMML80I", 320.0, 324.0)).thenReturn(Mono.empty());
        when(dataHubApi.getRoadName("ML80I", 320.0, 324.0)).thenReturn(Mono.just("Wyoming 80"));

        StepVerifier.create(generator.resolveRoadNames(roadSubEvent))
                .expectNext(List.of("Wyoming 80"))
                .verifyComplete();

        verify(dataHubApi).getRoadName("RMML80I", 320.0, 324.0);
        verify(dataHubApi).getRoadName("ML80I", 320.0, 324.0);
    }
}
