package com.wydot.message_generator.message_generators.cwz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.geojson.LineString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.type.LatLng;
import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.accessors.cwz.CwzRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.models.datahub.LatLngAndMilepost;
import com.wydot.message_generator.models.sdx.CosmosIdLink;
import com.wydot.message_generator.models.wz.cwz.CwzFeed;
import com.wydot.message_generator.models.wz.cwz.CwzFeedWrapper;
import com.wydot.message_generator.models.wz.cwz.RoadwayDirection;
import com.wydot.message_generator.models.wz.cwz.UnitOfMeasurement;
import com.wydot.message_generator.models.wz.cwz.WorkZoneRoadEvent;
import com.wydot.message_generator.sdx.SdxApiService;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import wyo.dot.protobuf.LineStringGeometry;
import wyo.dot.protobuf.PointArray;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;

class CwzMessageGeneratorAlternatingFlowTest {
    private static final long ROAD_EVENT_ID = 1001L;
    private static final double START_MEASURE = 320.0;
    private static final double END_MEASURE = 324.0;

    private CosmosIdLinkRepository cosmosIdLinkRepository;
    private CwzRepository cwzRepository;
    private DataHubApi dataHubApi;
    private SdxApiService sdxApi;
    private CwzProperties cwzProperties;
    private CwzMessageGenerator generator;

    @BeforeEach
    void setUp() {
        cosmosIdLinkRepository = mock(CosmosIdLinkRepository.class);
        cwzRepository = mock(CwzRepository.class);
        dataHubApi = mock(DataHubApi.class);
        sdxApi = mock(SdxApiService.class);
        cwzProperties = mock(CwzProperties.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        when(cwzProperties.isAlternatingEventGenerationEnabled()).thenReturn(true);
        when(cwzProperties.getDisabledRoadEventIds()).thenReturn(List.of());
        when(cwzProperties.getDisabledAlternatingRoadEventIds()).thenReturn(List.of());
        when(cosmosIdLinkRepository.findAllByRoadEventId(any())).thenReturn(List.of());
        generator = new CwzMessageGenerator(
                sdxApi,
                dataHubApi,
                cosmosIdLinkRepository,
                cwzProperties,
                cwzRepository,
                new ObjectMapper());

        when(dataHubApi.getRoadName("ML80D", START_MEASURE, END_MEASURE)).thenReturn(Mono.just("I-80"));
        when(dataHubApi.getRouteGeometryWithMeasures(anyString(), anyDouble(), anyDouble()))
                .thenReturn(Mono.error(new IllegalStateException("DataHub geometry unavailable")));
    }

    @Test
    void createsOppositeDirectionMessageWhenNoMatchingDeployedEventExists() {
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of());
        when(sdxApi.depositWorkZone(any(CwzFeed.class))).thenReturn(Mono.just("primary-id"),
                Mono.just("opposite-id"));

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .assertNext(links -> {
                    assertEquals(2, links.size());
                    assertFalse(links.get(0).isOppositeDirection());
                    assertTrue(links.get(1).isOppositeDirection());
                    assertEquals(1, links.get(0).getFeatureIds().size());
                    assertFalse(links.get(0).getFeatureIds().equals(links.get(1).getFeatureIds()));
                })
                .verifyComplete();

        ArgumentCaptor<CwzFeed> feeds = ArgumentCaptor.forClass(CwzFeed.class);
        verify(sdxApi, times(2)).depositWorkZone(feeds.capture());
        assertEquals(RoadwayDirection.EASTBOUND,
                feeds.getAllValues().get(0).getFeatures().getFirst().getProperties().getCoreDetails().getDirection());
        assertEquals(RoadwayDirection.WESTBOUND,
                feeds.getAllValues().get(1).getFeatures().getFirst().getProperties().getCoreDetails().getDirection());
        LineString primaryGeometry = (LineString) feeds.getAllValues().get(0)
                .getFeatures().getFirst().getGeometry();
        LineString fallbackOppositeGeometry = (LineString) feeds.getAllValues().get(1)
                .getFeatures().getFirst().getGeometry();
        assertEquals(List.of(
                new org.geojson.LngLatAlt(-105.0, 41.1),
                new org.geojson.LngLatAlt(-105.0, 41.0)), fallbackOppositeGeometry.getCoordinates());
        assertEquals(primaryGeometry.getCoordinates().reversed(), fallbackOppositeGeometry.getCoordinates());
        assertEquals(START_MEASURE, feeds.getAllValues().get(0).getFeatures().getFirst().getProperties()
                .getBeginningReferencePost());
        assertEquals(END_MEASURE, feeds.getAllValues().get(0).getFeatures().getFirst().getProperties()
                .getEndingReferencePost());
        assertEquals(END_MEASURE, feeds.getAllValues().get(1).getFeatures().getFirst().getProperties()
                .getBeginningReferencePost());
        assertEquals(START_MEASURE, feeds.getAllValues().get(1).getFeatures().getFirst().getProperties()
                .getEndingReferencePost());
        assertEquals(UnitOfMeasurement.MILES, feeds.getAllValues().get(0).getFeatures().getFirst().getProperties()
                .getReferencePostUnit());
        assertEquals(UnitOfMeasurement.MILES, feeds.getAllValues().get(1).getFeatures().getFirst().getProperties()
                .getReferencePostUnit());
        JsonNode serializedPrimary = new ObjectMapper().valueToTree(feeds.getAllValues().get(0));
        JsonNode serializedOpposite = new ObjectMapper().valueToTree(feeds.getAllValues().get(1));
        assertEquals(START_MEASURE, serializedPrimary.at("/features/0/properties/beginning_reference_post").asDouble());
        assertEquals(END_MEASURE, serializedPrimary.at("/features/0/properties/ending_reference_post").asDouble());
        assertEquals("miles", serializedPrimary.at("/features/0/properties/reference_post_unit").asText());
        assertEquals(END_MEASURE, serializedOpposite.at("/features/0/properties/beginning_reference_post").asDouble());
        assertEquals(START_MEASURE, serializedOpposite.at("/features/0/properties/ending_reference_post").asDouble());
        assertEquals("miles", serializedOpposite.at("/features/0/properties/reference_post_unit").asText());
        assertFalse(serializedPrimary.at("/features/0/properties").has("beginning_milepost"));
        assertFalse(serializedPrimary.at("/features/0/properties").has("ending_milepost"));
    }

    @Test
    void roundsReferencePostsToTwoDecimalPlacesForPrimaryAndOppositeFeeds() {
        double start = 320.126;
        double end = 324.987;
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of());
        when(sdxApi.depositWorkZone(any(CwzFeed.class))).thenReturn(Mono.just("primary-id"),
                Mono.just("opposite-id"));
        when(dataHubApi.getRoadName("ML80D", start, end)).thenReturn(Mono.just("I-80"));

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", start, end, true))))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<CwzFeed> feeds = ArgumentCaptor.forClass(CwzFeed.class);
        verify(sdxApi, times(2)).depositWorkZone(feeds.capture());
        WorkZoneRoadEvent primary = feeds.getAllValues().get(0).getFeatures().getFirst().getProperties();
        WorkZoneRoadEvent opposite = feeds.getAllValues().get(1).getFeatures().getFirst().getProperties();
        assertEquals(320.13, primary.getBeginningReferencePost());
        assertEquals(324.99, primary.getEndingReferencePost());
        assertEquals(324.99, opposite.getBeginningReferencePost());
        assertEquals(320.13, opposite.getEndingReferencePost());
    }

    @Test
    void doesNotCreateOppositeMessageWhenAlternatingGenerationIsDisabled() {
        when(cwzProperties.isAlternatingEventGenerationEnabled()).thenReturn(false);
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of());
        when(sdxApi.depositWorkZone(any(CwzFeed.class))).thenReturn(Mono.just("primary-id"));

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .assertNext(links -> {
                    assertEquals(1, links.size());
                    assertFalse(links.getFirst().isOppositeDirection());
                })
                .verifyComplete();

        verify(sdxApi, times(1)).depositWorkZone(any(CwzFeed.class));
    }

    @Test
    void usesGeometryFromOppositeRouteWhenAvailable() {
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of());
        when(sdxApi.depositWorkZone(any(CwzFeed.class))).thenReturn(Mono.just("primary-id"),
                Mono.just("opposite-id"));
        when(dataHubApi.getRoadName("ML80I", START_MEASURE, END_MEASURE)).thenReturn(Mono.just("I-80"));
        when(dataHubApi.getRouteGeometryWithMeasures("ML80D", END_MEASURE, START_MEASURE))
                .thenReturn(Mono.just(List.of(
                        new LatLngAndMilepost(
                                LatLng.newBuilder().setLatitude(42.0).setLongitude(-106.0).build(), END_MEASURE),
                        new LatLngAndMilepost(
                                LatLng.newBuilder().setLatitude(42.1).setLongitude(-106.1).build(), START_MEASURE))));

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80I", START_MEASURE, END_MEASURE, true))))
                .assertNext(links -> assertEquals(2, links.size()))
                .verifyComplete();

        ArgumentCaptor<CwzFeed> feeds = ArgumentCaptor.forClass(CwzFeed.class);
        verify(sdxApi, times(2)).depositWorkZone(feeds.capture());
        LineString oppositeGeometry = (LineString) feeds.getAllValues().get(1)
                .getFeatures().getFirst().getGeometry();
        assertEquals(List.of(
                new org.geojson.LngLatAlt(-106.0, 42.0),
                new org.geojson.LngLatAlt(-106.1, 42.1)), oppositeGeometry.getCoordinates());
        verify(dataHubApi).getRouteGeometryWithMeasures("ML80D", END_MEASURE, START_MEASURE);
    }

    @Test
    void skipsConfiguredRoadEventIdsAndDeletesPreviouslyPublishedMessages() {
        when(cwzProperties.getDisabledRoadEventIds()).thenReturn(List.of(ROAD_EVENT_ID));
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("duplicate-primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true));
        when(sdxApi.deleteWorkZone(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventSyncUpdated(links, roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .expectNext(false)
                .verifyComplete();

        verify(sdxApi, never()).depositWorkZone(any(CwzFeed.class));
        verify(sdxApi, never()).updateWorkZone(anyString(), any(CwzFeed.class));
        verify(sdxApi).deleteWorkZone("primary-id");
        verify(sdxApi).deleteWorkZone("duplicate-primary-id");
        verify(sdxApi).deleteWorkZone("opposite-id");
        verify(cosmosIdLinkRepository).delete("primary-id");
        verify(cosmosIdLinkRepository).delete("duplicate-primary-id");
        verify(cosmosIdLinkRepository).delete("opposite-id");
    }

    @Test
    void cleansExistingLinksWhenCreationIsDisabledForThatRoadEvent() {
        when(cwzProperties.getDisabledRoadEventIds()).thenReturn(List.of(ROAD_EVENT_ID));
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("duplicate-primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true));
        when(cosmosIdLinkRepository.findAllByRoadEventId(ROAD_EVENT_ID)).thenReturn(links);
        when(sdxApi.deleteWorkZone(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .assertNext(updatedLinks -> assertEquals(0, updatedLinks.size()))
                .verifyComplete();

        verify(sdxApi, never()).depositWorkZone(any(CwzFeed.class));
        verify(sdxApi).deleteWorkZone("primary-id");
        verify(sdxApi).deleteWorkZone("duplicate-primary-id");
        verify(sdxApi).deleteWorkZone("opposite-id");
    }

    @Test
    void removesStaleOppositeDuplicatesAndUpdatesReusedLinkMetadataWhenAlternatingIsDisabled() {
        when(cwzProperties.isAlternatingEventGenerationEnabled()).thenReturn(false);
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true),
                new CosmosIdLink("duplicate-opposite-id", ROAD_EVENT_ID, true));
        when(sdxApi.updateWorkZone(anyString(), any(CwzFeed.class))).thenReturn(Mono.empty());
        when(sdxApi.deleteWorkZone(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventSyncUpdated(links, roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .expectNext(true)
                .verifyComplete();

        ArgumentCaptor<CosmosIdLink> updatedLink = ArgumentCaptor.forClass(CosmosIdLink.class);
        verify(cosmosIdLinkRepository).update(updatedLink.capture());
        assertEquals("opposite-id", updatedLink.getValue().getCosmosId());
        assertFalse(updatedLink.getValue().isOppositeDirection());
        assertEquals(1, updatedLink.getValue().getFeatureIds().size());
        verify(sdxApi).updateWorkZone(org.mockito.ArgumentMatchers.eq("opposite-id"), any(CwzFeed.class));
        verify(sdxApi).deleteWorkZone("duplicate-opposite-id");
        verify(cosmosIdLinkRepository).delete("duplicate-opposite-id");
    }

    @Test
    void disablesAlternatingGenerationForConfiguredRoadEventIdsAndCleansUpOppositeDuplicates() {
        when(cwzProperties.getDisabledAlternatingRoadEventIds()).thenReturn(List.of(ROAD_EVENT_ID));
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true),
                new CosmosIdLink("duplicate-opposite-id", ROAD_EVENT_ID, true));
        when(sdxApi.updateWorkZone(anyString(), any(CwzFeed.class))).thenReturn(Mono.empty());
        when(sdxApi.deleteWorkZone(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventSyncUpdated(links, roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .expectNext(true)
                .verifyComplete();

        ArgumentCaptor<CosmosIdLink> updatedLink = ArgumentCaptor.forClass(CosmosIdLink.class);
        verify(cosmosIdLinkRepository).update(updatedLink.capture());
        assertEquals("opposite-id", updatedLink.getValue().getCosmosId());
        assertFalse(updatedLink.getValue().isOppositeDirection());
        verify(sdxApi, times(1)).updateWorkZone(anyString(), any(CwzFeed.class));
        verify(sdxApi, never()).depositWorkZone(any(CwzFeed.class));
        verify(sdxApi).deleteWorkZone("duplicate-opposite-id");
    }

    @Test
    void compressesGeometryForPrimaryAndOppositeGeneratedMessages() {
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of());
        when(sdxApi.depositWorkZone(any(CwzFeed.class))).thenReturn(Mono.just("primary-id"),
                Mono.just("opposite-id"));
        List<LatLng> path = List.of(
                LatLng.newBuilder().setLatitude(41.0).setLongitude(-105.0).build(),
                LatLng.newBuilder().setLatitude(41.0).setLongitude(-104.999).build(),
                LatLng.newBuilder().setLatitude(41.0).setLongitude(-104.998).build(),
                LatLng.newBuilder().setLatitude(41.0).setLongitude(-104.997).build(),
                LatLng.newBuilder().setLatitude(41.0).setLongitude(-104.996).build());
        RoadSubEvent.BaseLayer baseLayer = RoadSubEvent.BaseLayer.newBuilder()
                .addLanes(wyo.dot.protobuf.Lane.newBuilder()
                        .setStatus(wyo.dot.protobuf.LaneStatus.LANE_STATUS_ALTERNATING_FLOW))
                .build();
        RoadSubEvent subEvent = RoadSubEvent.newBuilder()
                .setId(11)
                .setRouteId("ML80D")
                .setBeginningMilepost(START_MEASURE)
                .setEndingMilepost(END_MEASURE)
                .setBeginningCrossStreet("Start Street")
                .setEndingCrossStreet("End Street")
                .setDirection(wyo.dot.protobuf.RoadwayDirection.ROADWAY_DIRECTION_EASTBOUND)
                .setBaseLayer(baseLayer)
                .setLineString(LineStringGeometry.newBuilder()
                        .setCoordinates(PointArray.newBuilder().addAllCoordinates(path)))
                .build();

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID), List.of(subEvent)))
                .assertNext(links -> assertEquals(2, links.size()))
                .verifyComplete();

        ArgumentCaptor<CwzFeed> feeds = ArgumentCaptor.forClass(CwzFeed.class);
        verify(sdxApi, times(2)).depositWorkZone(feeds.capture());
        assertEquals(4, ((org.geojson.LineString) feeds.getAllValues().get(0).getFeatures().getFirst().getGeometry())
                .getCoordinates().size());
        assertEquals(4, ((org.geojson.LineString) feeds.getAllValues().get(1).getFeatures().getFirst().getGeometry())
                .getCoordinates().size());
    }

    @Test
    void doesNotCreateDuplicateWhenOppositeRouteOverlapsByAtLeastTwoHundredMeters() {
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of(new CosmosIdLink("existing-id", 2002L)));
        when(cwzRepository.findLatestByRoadEventId(2002L)).thenReturn(CwzFeedWrapper.builder()
                .roadSubEvents(List.of(roadSubEvent(20, "ML80I", START_MEASURE, END_MEASURE, false)))
                .build());
        when(sdxApi.depositWorkZone(any(CwzFeed.class))).thenReturn(Mono.just("primary-id"));

        StepVerifier.create(generator.handleRoadEventCreated(roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .assertNext(links -> assertEquals(1, links.size()))
                .verifyComplete();

        verify(sdxApi, times(1)).depositWorkZone(any(CwzFeed.class));
    }

    @Test
    void updatesBothMessagesWhenAlternatingFlowContinues() {
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true));
        when(cosmosIdLinkRepository.findAll()).thenReturn(links);
        when(sdxApi.updateWorkZone(anyString(), any(CwzFeed.class))).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventUpdated(links, roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, true))))
                .assertNext(updatedLinks -> assertEquals(2, updatedLinks.size()))
                .verifyComplete();

        verify(sdxApi, times(2)).updateWorkZone(anyString(), any(CwzFeed.class));
        verify(sdxApi, never()).deleteWorkZone(anyString());
    }

    @Test
    void removesOppositeMessageWhenModificationRemovesAlternatingFlow() {
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true));
        when(cosmosIdLinkRepository.findAll()).thenReturn(links);
        when(sdxApi.updateWorkZone(anyString(), any(CwzFeed.class))).thenReturn(Mono.empty());
        when(sdxApi.deleteWorkZone("opposite-id")).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventUpdated(links, roadEvent(ROAD_EVENT_ID),
                List.of(roadSubEvent(10, "ML80D", START_MEASURE, END_MEASURE, false))))
                .assertNext(updatedLinks -> {
                    assertEquals(1, updatedLinks.size());
                    assertFalse(updatedLinks.getFirst().isOppositeDirection());
                })
                .verifyComplete();

        verify(sdxApi).updateWorkZone(org.mockito.ArgumentMatchers.eq("primary-id"), any(CwzFeed.class));
        verify(sdxApi).deleteWorkZone("opposite-id");
    }

    @Test
    void removesBothMessagesWhenRoadEventIsDeleted() {
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("primary-id", ROAD_EVENT_ID, false),
                new CosmosIdLink("opposite-id", ROAD_EVENT_ID, true));
        when(sdxApi.deleteWorkZone(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(generator.handleRoadEventsDeleted(links)).verifyComplete();

        verify(sdxApi).deleteWorkZone("primary-id");
        verify(sdxApi).deleteWorkZone("opposite-id");
    }

    private static RoadEvent roadEvent(long id) {
        return RoadEvent.newBuilder()
                .setId(id)
                .setEndDate(com.google.protobuf.Timestamp.newBuilder()
                        .setSeconds(Instant.now().plusSeconds(3600).getEpochSecond()))
                .build();
    }

    private static RoadSubEvent roadSubEvent(long id, String routeId, double start, double end,
            boolean alternatingFlow) {
        RoadSubEvent.BaseLayer.Builder baseLayer = RoadSubEvent.BaseLayer.newBuilder()
                .addLanes(wyo.dot.protobuf.Lane.newBuilder()
                        .setStatus(alternatingFlow
                                ? wyo.dot.protobuf.LaneStatus.LANE_STATUS_ALTERNATING_FLOW
                                : wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN));
        return RoadSubEvent.newBuilder()
                .setId(id)
                .setDirection(wyo.dot.protobuf.RoadwayDirection.ROADWAY_DIRECTION_EASTBOUND)
                .setRouteId(routeId)
                .setBeginningMilepost(start)
                .setEndingMilepost(end)
                .setBaseLayer(baseLayer)
                .setLineString(LineStringGeometry.newBuilder()
                        .setCoordinates(PointArray.newBuilder()
                                .addCoordinates(LatLng.newBuilder().setLatitude(41.0).setLongitude(-105.0))
                                .addCoordinates(LatLng.newBuilder().setLatitude(41.1).setLongitude(-105.0))))
                .build();
    }
}
