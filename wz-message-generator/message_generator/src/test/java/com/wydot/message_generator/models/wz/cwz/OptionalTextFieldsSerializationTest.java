package com.wydot.message_generator.models.wz.cwz;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class OptionalTextFieldsSerializationTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void omitsEmptyCrossStreetsAndDescriptionButKeepsNonEmptyValues() {
        WorkZoneRoadEvent event = WorkZoneRoadEvent.builder()
                .beginningCrossStreet("")
                .endingCrossStreet("Main Street")
                .coreDetails(RoadEventCoreDetails.builder().description("").build())
                .build();

        JsonNode serialized = objectMapper.valueToTree(event);

        assertThat(serialized.has("beginning_cross_street")).isFalse();
        assertThat(serialized.get("ending_cross_street").asText()).isEqualTo("Main Street");
        assertThat(serialized.get("core_details").has("description")).isFalse();
    }

    @Test
    void includesNonEmptyDescription() {
        RoadEventCoreDetails coreDetails = RoadEventCoreDetails.builder()
                .description("Road work ahead")
                .build();

        JsonNode serialized = objectMapper.valueToTree(coreDetails);

        assertThat(serialized.get("description").asText()).isEqualTo("Road work ahead");
    }
}
