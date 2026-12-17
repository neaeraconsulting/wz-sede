package com.wydot.message_generator.message_generators.cwz;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import org.geojson.LineString;
import org.geojson.LngLatAlt;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.accessors.cwz.CwzRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.models.wz.cwz.CwzFeed;
import com.wydot.message_generator.models.wz.cwz.RelatedRoadEvent;
import com.wydot.message_generator.models.wz.cwz.RelatedRoadEventType;
import com.wydot.message_generator.models.wz.cwz.RoadEventCoreDetails;
import com.wydot.message_generator.models.wz.cwz.RoadEventFeature;
import com.wydot.message_generator.models.wz.cwz.RoadwayDirection;
import com.wydot.message_generator.models.wz.cwz.UnitOfMeasurement;
import com.wydot.message_generator.models.wz.cwz.WorkZoneRoadEvent;
import com.wydot.message_generator.sdx.SdxApiService;

class CwzMessageGeneratorOppositeFeedTest {
    @Test
    void reversesDirectionalLocationFieldsAndGeometry() {
        LineString geometry = new LineString();
        geometry.add(new LngLatAlt(-105.0, 41.0));
        geometry.add(new LngLatAlt(-104.9, 41.1));

        WorkZoneRoadEvent properties = WorkZoneRoadEvent.builder()
                .coreDetails(RoadEventCoreDetails.builder().direction(RoadwayDirection.EASTBOUND).build())
                .beginningReferencePost(10.2)
                .endingReferencePost(12.4)
                .referencePostUnit(UnitOfMeasurement.MILES)
                .beginningCrossStreet("Start Street")
                .endingCrossStreet("End Street")
                .isStartDateVerified(true)
                .isEndDateVerified(false)
                .isStartPositionVerified(false)
                .isEndPositionVerified(true)
                .build();
        CwzFeed feed = CwzFeed.builder()
                .features(List.of(RoadEventFeature.builder()
                        .id("feature-id")
                        .properties(properties)
                        .geometry(geometry)
                        .build()))
                .build();
        CwzMessageGenerator generator = new CwzMessageGenerator(
                mock(SdxApiService.class),
                mock(DataHubApi.class),
                mock(CosmosIdLinkRepository.class),
                mock(CwzProperties.class, org.mockito.Mockito.RETURNS_DEEP_STUBS),
                mock(CwzRepository.class),
                new ObjectMapper());

        CwzFeed oppositeFeed = generator.createOppositeDirectionFeed(feed);
        RoadEventFeature oppositeFeature = oppositeFeed.getFeatures().getFirst();
        WorkZoneRoadEvent oppositeProperties = oppositeFeature.getProperties();
        LineString oppositeGeometry = (LineString) oppositeFeature.getGeometry();

        assertThat(oppositeProperties.getCoreDetails().getDirection()).isEqualTo(RoadwayDirection.WESTBOUND);
        assertThat(oppositeProperties.getBeginningReferencePost()).isEqualTo(12.4);
        assertThat(oppositeProperties.getEndingReferencePost()).isEqualTo(10.2);
        assertThat(oppositeProperties.getReferencePostUnit()).isEqualTo(UnitOfMeasurement.MILES);
        assertThat(oppositeProperties.getBeginningCrossStreet()).isEqualTo("End Street");
        assertThat(oppositeProperties.getEndingCrossStreet()).isEqualTo("Start Street");
        assertThat(oppositeProperties.getIsStartDateVerified()).isFalse();
        assertThat(oppositeProperties.getIsEndDateVerified()).isTrue();
        assertThat(oppositeProperties.getIsStartPositionVerified()).isTrue();
        assertThat(oppositeProperties.getIsEndPositionVerified()).isFalse();
        assertThat(oppositeFeature.getId())
                .isEqualTo(UUID.nameUUIDFromBytes("opposite_feature-id".getBytes(StandardCharsets.UTF_8)).toString())
                .isNotEqualTo("feature-id");
        assertThat(generator.createOppositeDirectionFeed(feed).getFeatures().getFirst().getId())
                .isEqualTo(oppositeFeature.getId());
        JsonNode serialized = new ObjectMapper().valueToTree(oppositeFeature.getProperties());
        assertThat(serialized.has("beginning_reference_post")).isTrue();
        assertThat(serialized.has("ending_reference_post")).isTrue();
        assertThat(serialized.get("reference_post_unit").asText()).isEqualTo("miles");
        assertThat(serialized.has("beginning_milepost")).isFalse();
        assertThat(serialized.has("ending_milepost")).isFalse();
        assertThat(oppositeGeometry.getCoordinates())
                .containsExactly(new LngLatAlt(-104.9, 41.1), new LngLatAlt(-105.0, 41.0));
    }

    @Test
    void reversesRelatedRoadEventsAndRemapsTheirIds() {
        String firstId = "feature-1";
        String middleId = "feature-2";
        String lastId = "feature-3";
        CwzFeed feed = CwzFeed.builder()
                .features(List.of(
                        feature(firstId, List.of(
                                related(middleId, RelatedRoadEventType.NEXT_IN_SEQUENCE),
                                related(lastId, RelatedRoadEventType.NEXT_IN_SEQUENCE))),
                        feature(middleId, List.of(
                                related(firstId, RelatedRoadEventType.FIRST_IN_SEQUENCE),
                                related(lastId, RelatedRoadEventType.NEXT_IN_SEQUENCE))),
                        feature(lastId, List.of(
                                related(firstId, RelatedRoadEventType.FIRST_IN_SEQUENCE),
                                related(middleId, RelatedRoadEventType.NEXT_IN_SEQUENCE)))))
                .build();
        CwzMessageGenerator generator = new CwzMessageGenerator(
                mock(SdxApiService.class),
                mock(DataHubApi.class),
                mock(CosmosIdLinkRepository.class),
                mock(CwzProperties.class, org.mockito.Mockito.RETURNS_DEEP_STUBS),
                mock(CwzRepository.class),
                new ObjectMapper());

        List<RoadEventFeature> oppositeFeatures = generator.createOppositeDirectionFeed(feed).getFeatures();
        String oppositeFirstId = oppositeFeatureId(lastId);
        String oppositeMiddleId = oppositeFeatureId(middleId);
        String oppositeLastId = oppositeFeatureId(firstId);

        assertThat(oppositeFeatures).extracting(RoadEventFeature::getId)
                .containsExactly(oppositeFirstId, oppositeMiddleId, oppositeLastId);
        assertThat(oppositeFeatures.get(0).getProperties().getCoreDetails().getRelatedRoadEvents())
                .extracting(RelatedRoadEvent::getId)
                .containsExactly(oppositeMiddleId, oppositeLastId);
        assertThat(oppositeFeatures.get(0).getProperties().getCoreDetails().getRelatedRoadEvents())
                .extracting(RelatedRoadEvent::getType)
                .containsExactly(RelatedRoadEventType.NEXT_IN_SEQUENCE, RelatedRoadEventType.NEXT_IN_SEQUENCE);
        assertThat(oppositeFeatures.get(1).getProperties().getCoreDetails().getRelatedRoadEvents())
                .extracting(RelatedRoadEvent::getId)
                .containsExactly(oppositeFirstId, oppositeLastId);
        assertThat(oppositeFeatures.get(1).getProperties().getCoreDetails().getRelatedRoadEvents())
                .extracting(RelatedRoadEvent::getType)
                .containsExactly(RelatedRoadEventType.FIRST_IN_SEQUENCE, RelatedRoadEventType.NEXT_IN_SEQUENCE);
        assertThat(oppositeFeatures.get(2).getProperties().getCoreDetails().getRelatedRoadEvents())
                .extracting(RelatedRoadEvent::getId)
                .containsExactly(oppositeFirstId, oppositeMiddleId);
        assertThat(oppositeFeatures.get(2).getProperties().getCoreDetails().getRelatedRoadEvents())
                .extracting(RelatedRoadEvent::getType)
                .containsExactly(RelatedRoadEventType.FIRST_IN_SEQUENCE, RelatedRoadEventType.NEXT_IN_SEQUENCE);
    }

    private RoadEventFeature feature(String id, List<RelatedRoadEvent> relatedRoadEvents) {
        return RoadEventFeature.builder()
                .id(id)
                .properties(WorkZoneRoadEvent.builder()
                        .coreDetails(RoadEventCoreDetails.builder()
                                .direction(RoadwayDirection.EASTBOUND)
                                .relatedRoadEvents(relatedRoadEvents)
                                .build())
                        .referencePostUnit(UnitOfMeasurement.MILES)
                        .build())
                .build();
    }

    private RelatedRoadEvent related(String id, RelatedRoadEventType type) {
        return RelatedRoadEvent.builder().id(id).type(type).build();
    }

    private String oppositeFeatureId(String featureId) {
        return UUID.nameUUIDFromBytes(("opposite_" + featureId).getBytes(StandardCharsets.UTF_8)).toString();
    }
}
