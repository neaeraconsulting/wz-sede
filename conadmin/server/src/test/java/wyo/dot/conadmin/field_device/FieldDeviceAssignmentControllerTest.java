package wyo.dot.conadmin.field_device;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;
import wyo.dot.conadmin.util.BaseTestContainerTest;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FieldDeviceAssignmentControllerTest extends BaseTestContainerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private FieldDeviceRepository fieldDeviceRepository;
  @Autowired private ProjectRepository projectRepository;
  @Autowired private RoadEventRepository roadEventRepository;

  @Test
  void testAssignmentEndpoints() throws Exception {
    // Setup
    FieldDeviceDbo device = new FieldDeviceDbo();
    device.setId("TEST-DEVICE-1");
    device.setName("Test Device");
    device.setSerialNumber("123");
    device.setMake("Make");
    device.setModel("Model");
    device.setStatus(FieldDeviceDbo.FieldDeviceStatus.OK);
    device.setType(FieldDeviceDbo.FieldDeviceType.CAMERA);
    GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
    Point point = geometryFactory.createPoint(new Coordinate(0, 0));
    device.setGeoJSON(point);
    fieldDeviceRepository.save(device);

    RoadEventDbo roadEvent = new RoadEventDbo();
    roadEvent.setExternalId(123L);
    roadEvent.setName("Test Road Event");
    roadEvent.setStatus(RoadEventStatus.ACTIVE);
    roadEvent.setWorkZoneType(WorkZoneType.STATIC);
    roadEvent.setGeojson(geometryFactory.createPoint(new Coordinate(0, 0)));
    roadEvent = roadEventRepository.save(roadEvent);

    ProjectDbo project = new ProjectDbo();
    project.setProjectNumber("123");
    project.setName("Test Project");
    project.setStatus("A");
    project.setDistricts("12345");
    project.setRoadEvent(roadEvent);
    project = projectRepository.save(project);

    // Test Assign Project
    mockMvc
        .perform(
            post(
                "/api/field-devices/{deviceId}/assign-project/{projectId}",
                device.getId(),
                project.getKey()))
        .andExpect(status().isNoContent());

    // Test Unassign Project
    mockMvc
        .perform(
            post(
                "/api/field-devices/{deviceId}/unassign-project/{projectId}",
                device.getId(),
                project.getKey()))
        .andExpect(status().isNoContent());

    // Test Assign Road Event
    mockMvc
        .perform(
            post(
                "/api/field-devices/{deviceId}/assign-road-event/{roadEventId}",
                device.getId(),
                roadEvent.getId()))
        .andExpect(status().isNoContent());

    // Test Unassign Road Event
    mockMvc
        .perform(
            post(
                "/api/field-devices/{deviceId}/unassign-road-event/{roadEventId}",
                device.getId(),
                roadEvent.getId()))
        .andExpect(status().isNoContent());
  }
}
