package com.wydot.message_generator.utilities;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.geojson.LngLatAlt;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class PathHistoryCompressionTest {
    @Test
    void calculatesChordLengthInMeters() {
        LngLatAlt point1 = new LngLatAlt(-105.02518638968468, 39.776638166930375);
        LngLatAlt point2 = new LngLatAlt(-105.02523601055145, 39.771953483109826);

        assertThat(PathHistoryCompression.getChordLength(point1, point2))
                .isCloseTo(520, within(5.0));
    }

    @Test
    void compressesReferenceFixtureToEightyPoints() throws IOException {
        try (InputStream fixture = getClass().getResourceAsStream("/data/path_compression_valid_path.json")) {
            assertThat(fixture).isNotNull();
            JsonNode coordinates = new ObjectMapper().readTree(fixture)
                    .path("features").get(0)
                    .path("geometry").path("coordinates");
            List<LngLatAlt> path = new ArrayList<>();
            for (JsonNode coordinate : coordinates) {
                path.add(new LngLatAlt(coordinate.get(0).asDouble(), coordinate.get(1).asDouble()));
            }

            assertThat(PathHistoryCompression.generateCompressedPath(path)).hasSize(80);
        }
    }

    @Test
    void leavesEmptyPathEmpty() {
        assertThat(PathHistoryCompression.generateCompressedPath(List.of())).isEmpty();
    }

    @Test
    void leavesPathsOfThreePointsOrFewerUnchanged() {
        List<LngLatAlt> path = List.of(
                new LngLatAlt(-105.0, 41.0),
                new LngLatAlt(-104.9, 41.1),
                new LngLatAlt(-104.8, 41.2));

        assertThat(PathHistoryCompression.generateCompressedPath(path)).isSameAs(path);
    }
}
