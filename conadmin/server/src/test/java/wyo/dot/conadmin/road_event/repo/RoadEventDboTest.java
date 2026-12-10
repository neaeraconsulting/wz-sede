package wyo.dot.conadmin.road_event.repo;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.locationtech.jts.geom.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.util.GeoFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoadEventDbo.recalculateGeojson Unit Tests")
class RoadEventDboTest {

  private RoadEventDbo roadEvent;
  private GeometryFactory geometryFactory = new GeometryFactory();

  @Mock private RoadSubEventDbo mockSubEvent1;
  @Mock private RoadSubEventDbo mockSubEvent2;
  @Mock private RoadSubEventDbo mockSubEvent3;

  @BeforeEach
  void setUp() {
    roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(1L);
  }

  @Test
  @DisplayName("Happy path: recalculate geometry with multiple valid sub-events")
  void testRecalculateGeojsonWithMultipleValidSubEvents() {
    // Arrange
    Geometry geom1 = GeoFixtures.buildFakeGeometry();
    Geometry geom2 = GeoFixtures.buildFakeGeometry();

    when(mockSubEvent1.getGeojson()).thenReturn(geom1);
    when(mockSubEvent2.getGeojson()).thenReturn(geom2);

    roadEvent.setRoadSubEvents(new LinkedHashSet<>(Arrays.asList(mockSubEvent1, mockSubEvent2)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getBbox()).isNotNull();
    assertThat(roadEvent.getBbox()).isInstanceOf(Polygon.class);
  }

  @Test
  @DisplayName("Happy path: recalculate with single sub-event")
  void testRecalculateGeojsonWithSingleSubEvent() {
    // Arrange
    Geometry geom = GeoFixtures.buildFakeLineString(geometryFactory);
    when(mockSubEvent1.getGeojson()).thenReturn(geom);

    roadEvent.setRoadSubEvents(new LinkedHashSet<>(Collections.singletonList(mockSubEvent1)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getBbox()).isNotNull();
    assertThat(roadEvent.getGeojson().getCoordinates()).isNotEmpty();
  }

  @Test
  @DisplayName("Happy path: recalculate with varied geometry types")
  void testRecalculateGeojsonWithVariedGeometryTypes() {
    // Arrange
    Geometry geom1 = GeoFixtures.buildFakeGeometry();
    Geometry geom2 = GeoFixtures.buildFakeGeometry();
    Geometry geom3 = GeoFixtures.buildFakeGeometry();

    when(mockSubEvent1.getGeojson()).thenReturn(geom1);
    when(mockSubEvent2.getGeojson()).thenReturn(geom2);
    when(mockSubEvent3.getGeojson()).thenReturn(geom3);

    roadEvent.setRoadSubEvents(
        new LinkedHashSet<>(Arrays.asList(mockSubEvent1, mockSubEvent2, mockSubEvent3)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getGeojson().isValid()).isTrue();
    assertThat(roadEvent.getBbox()).isNotNull();
  }

  @Test
  @DisplayName("Edge case: empty roadSubEvents collection")
  void testRecalculateGeojsonWithEmptySubEvents() {
    // Arrange
    roadEvent.setRoadSubEvents(new LinkedHashSet<>());

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNull();
    assertThat(roadEvent.getBbox()).isNull();
  }

  @Test
  @DisplayName("Edge case: all sub-events have null geometries")
  void testRecalculateGeojsonWithAllNullGeometries() {
    // Arrange
    when(mockSubEvent1.getGeojson()).thenReturn(null);
    when(mockSubEvent2.getGeojson()).thenReturn(null);
    when(mockSubEvent3.getGeojson()).thenReturn(null);

    roadEvent.setRoadSubEvents(
        new LinkedHashSet<>(Arrays.asList(mockSubEvent1, mockSubEvent2, mockSubEvent3)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNull();
    assertThat(roadEvent.getBbox()).isNull();
  }

  @Test
  @DisplayName("Edge case: mixed null and valid geometries filtered correctly")
  void testRecalculateGeojsonWithMixedNullAndValidGeometries() {
    // Arrange
    Geometry geom1 = GeoFixtures.buildFakeGeometry();
    Geometry geom2 = GeoFixtures.buildFakeGeometry();

    when(mockSubEvent1.getGeojson()).thenReturn(null);
    when(mockSubEvent2.getGeojson()).thenReturn(geom1);
    when(mockSubEvent3.getGeojson()).thenReturn(geom2);

    roadEvent.setRoadSubEvents(
        new LinkedHashSet<>(Arrays.asList(mockSubEvent1, mockSubEvent2, mockSubEvent3)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getBbox()).isNotNull();
    verify(mockSubEvent1, times(1)).getGeojson();
    verify(mockSubEvent2, times(1)).getGeojson();
    verify(mockSubEvent3, times(1)).getGeojson();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 5, 10})
  @DisplayName("Parameterized: recalculate with varying number of sub-events")
  void testRecalculateGeojsonWithVaryingSubEventCounts(int count) {
    // Arrange
    List<RoadSubEventDbo> subEvents = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      RoadSubEventDbo mockSubEvent = mock(RoadSubEventDbo.class);
      Geometry geom;
      if (i % 2 == 0) {
        geom = GeoFixtures.buildFakeLineString(geometryFactory);
      } else {
        geom = GeoFixtures.buildFakeLineString(geometryFactory);
      }
      when(mockSubEvent.getGeojson()).thenReturn(geom);
      subEvents.add(mockSubEvent);
    }

    roadEvent.setRoadSubEvents(new LinkedHashSet<>(subEvents));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getBbox()).isNotNull();
    assertThat(roadEvent.getBbox().getCoordinates()).isNotEmpty();
  }

  @Test
  @DisplayName("Input validation: bbox is correctly calculated as polygon from geometry")
  void testBboxCalculationFromGeometry() {
    // Arrange
    Geometry geometry = GeoFixtures.buildFakeLineString(geometryFactory);
    when(mockSubEvent1.getGeojson()).thenReturn(geometry);
    roadEvent.setRoadSubEvents(new LinkedHashSet<>(Collections.singletonList(mockSubEvent1)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getBbox()).isNotNull();
    assertThat(roadEvent.getBbox()).isInstanceOf(Polygon.class);
    Envelope envelope = roadEvent.getBbox().getEnvelopeInternal();
    assertThat(envelope.getArea()).isGreaterThanOrEqualTo(0);
  }

  @Test
  @DisplayName("Input validation: geometry factory is initialized correctly")
  void testGeometryFactoryInitialization() {
    // Arrange
    Geometry geom = GeoFixtures.buildFakeJTSPoint();
    when(mockSubEvent1.getGeojson()).thenReturn(geom);

    roadEvent.setRoadSubEvents(new LinkedHashSet<>(Collections.singletonList(mockSubEvent1)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getGeojson().getFactory()).isNotNull();
  }

  @Test
  @DisplayName("Input validation: union operation produces valid geometry")
  void testUnionProducesValidGeometry() {
    // Arrange
    Geometry geom1 = GeoFixtures.buildFakeGeometry();
    Geometry geom2 = GeoFixtures.buildFakeGeometry();

    when(mockSubEvent1.getGeojson()).thenReturn(geom1);
    when(mockSubEvent2.getGeojson()).thenReturn(geom2);

    roadEvent.setRoadSubEvents(new LinkedHashSet<>(Arrays.asList(mockSubEvent1, mockSubEvent2)));

    // Act
    roadEvent.recalculateGeojson();

    // Assert
    assertThat(roadEvent.getGeojson()).isNotNull();
    assertThat(roadEvent.getGeojson().isValid()).isTrue();
  }
}
