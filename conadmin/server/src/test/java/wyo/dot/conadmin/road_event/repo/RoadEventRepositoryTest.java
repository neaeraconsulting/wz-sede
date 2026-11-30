package wyo.dot.conadmin.road_event.repo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.history.RevisionMetadata;
import org.springframework.data.history.Revisions;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.GeoFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.kafka.admin.auto-create=false",
      "spring.kafka.listener.auto-startup=false"
    })
class RoadEventRepositoryTest extends BaseTestContainerTest {
  @Autowired private RoadEventRepository roadEventRepository;

  @Test
  void testCreateAndReadRoadEvent() {
    // Create a RoadEvent
    RoadEventDbo roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(null);
    RoadEventDbo savedRoadEvent = roadEventRepository.save(roadEvent);

    // Verify it was saved
    assertNotNull(savedRoadEvent.getId());

    // Read it back
    RoadEventDbo retrievedRoadEvent =
        roadEventRepository.findById(savedRoadEvent.getId()).orElseThrow();

    // Verify fields match
    assertEquals(roadEvent.getName(), retrievedRoadEvent.getName());
    assertEquals(roadEvent.getDescription(), retrievedRoadEvent.getDescription());
    assertEquals(roadEvent.getStatus(), retrievedRoadEvent.getStatus());
    assertEquals(roadEvent.getWorkZoneType(), retrievedRoadEvent.getWorkZoneType());

    // Verify geometry is calculated
    assertNotNull(retrievedRoadEvent.getGeojson());
    assertNotNull(retrievedRoadEvent.getCenterPoint());

    var geojson = retrievedRoadEvent.getGeojson();
    assertEquals(
        geojson.getCentroid(),
        retrievedRoadEvent.getCenterPoint(),
        "Center point should match GeoJSON centroid");

    // Verify audit trail
    assertRoadEventAuditTrail(savedRoadEvent.getId(), 1, RevisionMetadata.RevisionType.INSERT);
  }

  @Test
  void testUpdateRoadEvent() {
    // Create a RoadEvent
    RoadEventDbo roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(null);
    RoadEventDbo savedRoadEvent = roadEventRepository.save(roadEvent);

    // Update the RoadEvent
    String newName = "Updated Road Event";
    String newDescription = "Updated Description";
    savedRoadEvent.setName(newName);
    savedRoadEvent.setDescription(newDescription);
    savedRoadEvent.setGeojson(GeoFixtures.buildFakeGeometry());

    RoadEventDbo updatedRoadEvent = roadEventRepository.save(savedRoadEvent);

    // Verify updates
    assertEquals(newName, updatedRoadEvent.getName());
    assertEquals(newDescription, updatedRoadEvent.getDescription());

    // Verify geometry is calculated
    assertNotNull(updatedRoadEvent.getGeojson());
    assertNotNull(updatedRoadEvent.getCenterPoint());

    var geojson = updatedRoadEvent.getGeojson();
    assertEquals(
        geojson.getCentroid(),
        updatedRoadEvent.getCenterPoint(),
        "Center point should match GeoJSON centroid");

    // Verify audit trail shows both INSERT and UPDATE
    assertRoadEventAuditTrail(savedRoadEvent.getId(), 2, RevisionMetadata.RevisionType.UPDATE);
  }

  /**
   * Helper method to assert the audit trail for a RoadEventDbo.
   */
  private void assertRoadEventAuditTrail(
      Long roadEventId,
      int expectedRevisionCount,
      RevisionMetadata.RevisionType expectedLastRevisionType) {
    Revisions<Integer, RoadEventDbo> revisions = roadEventRepository.findRevisions(roadEventId);
    assertNotNull(revisions, "Revisions should not be null for RoadEventDbo " + roadEventId);
    assertFalse(
        revisions.getContent().isEmpty(),
        "Revisions should not be empty for RoadEventDbo " + roadEventId);
    assertEquals(
        expectedRevisionCount,
        revisions.getContent().size(),
        "Expected " + expectedRevisionCount + " revisions for RoadEventDbo " + roadEventId);
    assertEquals(
        RevisionMetadata.RevisionType.INSERT,
        revisions.getContent().getFirst().getMetadata().getRevisionType(),
        "First revision should be INSERT for RoadEventDbo " + roadEventId);
    assertEquals(
        expectedLastRevisionType,
        revisions.getContent().getLast().getMetadata().getRevisionType(),
        "Last revision should be " + expectedLastRevisionType + " for RoadEventDbo " + roadEventId);
  }
}
