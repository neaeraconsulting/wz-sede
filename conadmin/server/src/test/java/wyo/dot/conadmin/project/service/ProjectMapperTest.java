package wyo.dot.conadmin.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wyo.dot.conadmin.field_device.FieldDeviceRoadEventAssignmentDbo;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.layer.service.BaseLayerPutDto;
import wyo.dot.conadmin.road_sub_event.layer.service.LayerMapper;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneStatus;
import wyo.dot.conadmin.road_sub_event.repo.LaneType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.LanePutDto;
import wyo.dot.conadmin.util.FieldDeviceDboFixtures;
import wyo.dot.conadmin.util.MapperTestConfiguration;
import wyo.dot.conadmin.util.ProjectFixtures;

@DisplayName("ProjectMapper.putDtoToDbo Tests")
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {MapperTestConfiguration.class, JacksonAutoConfiguration.class})
class ProjectMapperTest {

  @Autowired private ProjectMapper projectMapper;

  @Autowired private LayerMapper layerMapper;

  @Test
  @DisplayName("Happy path: Should map all fields correctly from ProjectPutDto to ProjectDbo")
  void testPutDtoToDbo_HappyPath() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(42L);
    request.setDistrictIds(List.of(1, 3, 5));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo -> assertThat(dbo.getKey()).isEqualTo(42L),
            dbo -> assertThat(dbo.getName()).isEqualTo(request.getName()),
            dbo -> assertThat(dbo.getProjectNumber()).isEqualTo(request.getNumber()),
            dbo -> assertThat(dbo.getTmcNotes()).isEqualTo(request.getNotes()),
            dbo -> assertThat(dbo.getDistricts()).isEqualTo("1-3-5"),
            dbo -> assertThat(dbo.getCreatedAt()).isNull(),
            dbo -> assertThat(dbo.getContractorFk()).isNull(),
            dbo -> assertThat(dbo.getLastUpdated()).isNull());
  }

  @ParameterizedTest
  @DisplayName("Input validation: Should handle various district ID combinations")
  @MethodSource("provideDistrictCombinations")
  void testPutDtoToDbo_DistrictMapping(List<Integer> districtIds, String expectedDistricts) {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(1L);
    request.setDistrictIds(districtIds);

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result.getDistricts()).isEqualTo(expectedDistricts);
  }

  private static java.util.stream.Stream<Arguments> provideDistrictCombinations() {
    return java.util.stream.Stream.of(
        arguments(List.of(1), "1----"),
        arguments(List.of(1, 2), "12---"),
        arguments(List.of(1, 2, 3, 4, 5), "12345"),
        arguments(List.of(2, 4), "-2-4-"),
        arguments(List.of(5), "----5"));
  }

  @Test
  @DisplayName("Edge case 1: Empty district IDs should map to '-----'")
  void testPutDtoToDbo_EmptyDistricts() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(100L);
    request.setDistrictIds(new ArrayList<>());

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result.getDistricts()).isEqualTo("-----");
  }

  @Test
  @DisplayName("Edge case 2: Null district IDs should map to '-----'")
  void testPutDtoToDbo_NullDistricts() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(100L);
    request.setDistrictIds(null);

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result.getDistricts()).isEqualTo("-----");
  }

  @ParameterizedTest
  @DisplayName("Input validation: Should handle null and empty optional fields")
  @MethodSource("provideOptionalFieldCombinations")
  void testPutDtoToDbo_OptionalFields(String notes, Boolean hasStartAt, Boolean hasEndAt) {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(200L);
    request.setNotes(notes);
    if (!hasStartAt) {
      request.setStartAt(null);
    }
    if (!hasEndAt) {
      request.setEndAt(null);
    }
    request.setDistrictIds(List.of(1, 2));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result).isNotNull().satisfies(dbo -> assertThat(dbo.getTmcNotes()).isEqualTo(notes));
  }

  private static java.util.stream.Stream<Arguments> provideOptionalFieldCombinations() {
    return java.util.stream.Stream.of(
        arguments(null, false, false),
        arguments("", false, false),
        arguments("Some notes", false, false),
        arguments(null, true, false),
        arguments(null, false, true),
        arguments("Custom notes", true, true));
  }

  @Test
  @DisplayName("Input validation: Should ignore system-defined and service-set fields")
  void testPutDtoToDbo_IgnoredFields() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(300L);
    request.setDistrictIds(List.of(1));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then - these fields should remain null as specified in the mapping
    assertThat(result)
        .satisfies(
            dbo -> assertThat(dbo.getCreatedAt()).isNull(),
            dbo -> assertThat(dbo.getContractorFk()).isNull(),
            dbo -> assertThat(dbo.getLastUpdated()).isNull());
  }

  @Test
  @DisplayName("Input validation: Should map date/time fields correctly when provided")
  void testPutDtoToDbo_DateTimeMapping() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(400L);
    request.setDistrictIds(List.of(2, 3, 4));
    request.setStartAt(LocalDate.of(2026, 4, 22));
    request.setEndAt(LocalDate.of(2026, 12, 5));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then - DateTimeMapper should convert LocalDate to String (yyyyMMdd format)
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo -> assertThat(dbo.getStartDate()).isEqualTo("20260422"),
            dbo -> assertThat(dbo.getCompletionDate()).isEqualTo("20261205"));
  }

  @Test
  @DisplayName("Edge case 3: All districts selected should map correctly")
  void testPutDtoToDbo_AllDistrictsSelected() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(500L);
    request.setDistrictIds(List.of(1, 2, 3, 4, 5));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result.getDistricts()).isEqualTo("12345").hasSize(5).doesNotHaveToString("-");
  }

  @Test
  @DisplayName("Happy path: Should preserve all required fields mapping")
  void testPutDtoToDbo_RequiredFieldsPreserved() {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(600L);
    request.setDistrictIds(List.of(3));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result)
        .isNotNull()
        .extracting(
            ProjectDbo::getKey,
            ProjectDbo::getName,
            ProjectDbo::getProjectNumber,
            ProjectDbo::getTmcNotes,
            ProjectDbo::getDistricts)
        .containsExactly(600L, request.getName(), request.getNumber(), request.getNotes(), "--3--");
  }

  @ParameterizedTest
  @DisplayName("Input validation: Should handle various status values")
  @MethodSource("provideStatusValues")
  void testPutDtoToDbo_StatusMapping(ProjectStatusDto status) {
    // Given
    ProjectPutDto request = ProjectFixtures.buildFakeProjectPutDto(700L);
    request.setStatus(status);
    request.setDistrictIds(List.of(1));

    // When
    ProjectDbo result = projectMapper.putDtoToDbo(request);

    // Then
    assertThat(result).isNotNull();
  }

  private static java.util.stream.Stream<ProjectStatusDto> provideStatusValues() {
    return java.util.stream.Stream.of(ProjectStatusDto.ACTIVE, ProjectStatusDto.SUSPENDED);
  }

  @Test
  @DisplayName(
      "Happy path: Should map field devices from ProjectDbo to ProjectGetDto via RoadEvent")
  void testToDto_FieldDevicesMapping() {
    // Given
    ProjectDbo projectDbo =
        ProjectFixtures.getProjectDbo(
            java.time.OffsetDateTime.now(), java.time.OffsetDateTime.now().plusDays(30));

    // RoadEventMapper.toDto fails if we have JTS geometry but no jackson config for it in this test
    // context
    // So we use a DBO with no geometry for this mapping test
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(123L);
    roadEvent.setExternalId(456L);
    roadEvent.setName("Test Road Event");
    roadEvent.setStatus(RoadEventStatus.ACTIVE);
    projectDbo.setRoadEvent(roadEvent);

    var assignment1 = new FieldDeviceRoadEventAssignmentDbo();
    assignment1.setFieldDevice(FieldDeviceDboFixtures.buildFakeFieldDevice());
    assignment1.setRoadEvent(roadEvent);

    var assignment2 = new FieldDeviceRoadEventAssignmentDbo();
    assignment2.setFieldDevice(FieldDeviceDboFixtures.buildFakeFieldDevice());
    assignment2.setRoadEvent(roadEvent);

    roadEvent.setFieldDevices(Set.of(assignment1, assignment2));

    // When
    ProjectGetDto result = projectMapper.toDto(projectDbo, null, new ArrayList<>());

    // Then
    assertThat(result).isNotNull().satisfies(dto -> assertThat(dto.getDevices()).hasSize(2));
  }

  @Test
  @DisplayName("Happy path: Should map basic ISO project dates to LocalDate in ProjectGetDto")
  void testToDto_DateMapping() {
    // Given
    ProjectDbo projectDbo =
        ProjectFixtures.getProjectDbo(
            java.time.OffsetDateTime.now(), java.time.OffsetDateTime.now().plusDays(30));
    projectDbo.setStartDate("20260422");
    projectDbo.setCompletionDate("20271015");

    // When
    ProjectGetDto result = projectMapper.toDto(projectDbo, null, new ArrayList<>());

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dto -> assertThat(dto.getStartAt()).isEqualTo(LocalDate.of(2026, 4, 22)),
            dto -> assertThat(dto.getEndAt()).isEqualTo(LocalDate.of(2027, 10, 15)));
  }

  @Test
  @DisplayName("LayerMapper: Happy path - Should map BaseLayerPutDto to BaseLayerDbo correctly")
  void testLayerMapper_BaseLayerPutDtoToEntity_HappyPath() {
    // Given
    BaseLayerPutDto baseLayerPutDto = new BaseLayerPutDto();
    baseLayerPutDto.setId(101L);
    baseLayerPutDto.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED);
    baseLayerPutDto.setRoadSurfaceType(RoadSurfaceType.PAVED);
    baseLayerPutDto.setLanes(buildSampleLanePutDtos(3));

    // When
    BaseLayerDbo result = layerMapper.putDtoToEntity(baseLayerPutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo ->
                assertThat(dbo.getVehicleImpact())
                    .isEqualTo(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED),
            dbo -> assertThat(dbo.getRoadSurfaceType()).isEqualTo(RoadSurfaceType.PAVED),
            dbo -> assertThat(dbo.getRoadSubEvent()).isNull(), // Should be ignored
            dbo -> assertThat(dbo.getCreatedAt()).isNull(), // Should be ignored
            dbo -> assertThat(dbo.getLastUpdatedAt()).isNull()); // Should be ignored
  }

  @Test
  @DisplayName("LayerMapper: Edge case - Empty lanes list should map correctly")
  void testLayerMapper_BaseLayerPutDtoToEntity_EmptyLanes() {
    // Given
    BaseLayerPutDto baseLayerPutDto = new BaseLayerPutDto();
    baseLayerPutDto.setId(102L);
    baseLayerPutDto.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN);
    baseLayerPutDto.setRoadSurfaceType(RoadSurfaceType.GRAVEL);
    baseLayerPutDto.setLanes(new ArrayList<>());

    // When
    BaseLayerDbo result = layerMapper.putDtoToEntity(baseLayerPutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo ->
                assertThat(dbo.getVehicleImpact())
                    .isEqualTo(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN),
            dbo -> assertThat(dbo.getRoadSurfaceType()).isEqualTo(RoadSurfaceType.GRAVEL),
            dbo -> assertThat(dbo.getLanes()).isEmpty());
  }

  @ParameterizedTest
  @DisplayName("LayerMapper: Input validation - Should handle various VehicleImpact types")
  @MethodSource("provideVehicleImpactCombinations")
  void testLayerMapper_BaseLayerPutDtoToEntity_VehicleImpact(
      VehicleImpact impact, RoadSurfaceType surface) {
    // Given
    BaseLayerPutDto baseLayerPutDto = new BaseLayerPutDto();
    baseLayerPutDto.setVehicleImpact(impact);
    baseLayerPutDto.setRoadSurfaceType(surface);
    baseLayerPutDto.setLanes(buildSampleLanePutDtos(2));

    // When
    BaseLayerDbo result = layerMapper.putDtoToEntity(baseLayerPutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .extracting(BaseLayerDbo::getVehicleImpact, BaseLayerDbo::getRoadSurfaceType)
        .containsExactly(impact, surface);
  }

  private static java.util.stream.Stream<Arguments> provideVehicleImpactCombinations() {
    return java.util.stream.Stream.of(
        arguments(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_CLOSED, RoadSurfaceType.PAVED),
        arguments(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED, RoadSurfaceType.GRAVEL),
        arguments(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN, RoadSurfaceType.DIRT),
        arguments(VehicleImpact.VEHICLE_IMPACT_FLAGGING, RoadSurfaceType.GROOVED));
  }

  @Test
  @DisplayName(
      "LayerMapper: Happy path - Should map LanePutDto to LaneDbo correctly within BaseLayer context")
  void testLayerMapper_LanePutDtoToEntity_HappyPath() {
    // Given
    LanePutDto lanePutDto = new LanePutDto();
    lanePutDto.setLaneType(LaneType.LANE_TYPE_EXIT_RAMP);
    lanePutDto.setLaneStatus(LaneStatus.LANE_STATUS_MERGE_LEFT);

    // When
    LaneDbo result = layerMapper.putDtoToDbo(lanePutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo -> assertThat(dbo.getId()).isNull(), // ID should be ignored for new records
            dbo -> assertThat(dbo.getLaneType()).isEqualTo(LaneType.LANE_TYPE_EXIT_RAMP),
            dbo -> assertThat(dbo.getLaneStatus()).isEqualTo(LaneStatus.LANE_STATUS_MERGE_LEFT),
            dbo -> assertThat(dbo.getBaseLayer()).isNull()); // Should be ignored
  }

  @ParameterizedTest
  @DisplayName(
      "LayerMapper: Input validation - Should handle all LaneType and LaneStatus combinations")
  @MethodSource("provideLaneTypeCombinations")
  void testLayerMapper_LanePutDtoToEntity_LaneTypes(LaneType laneType, LaneStatus laneStatus) {
    // Given
    LanePutDto lanePutDto = new LanePutDto();
    lanePutDto.setLaneType(laneType);
    lanePutDto.setLaneStatus(laneStatus);

    // When
    LaneDbo result = layerMapper.putDtoToDbo(lanePutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .extracting(LaneDbo::getLaneType, LaneDbo::getLaneStatus)
        .containsExactly(laneType, laneStatus);
  }

  private static java.util.stream.Stream<Arguments> provideLaneTypeCombinations() {
    return java.util.stream.Stream.of(
        arguments(LaneType.LANE_TYPE_GENERAL, LaneStatus.LANE_STATUS_OPEN),
        arguments(LaneType.LANE_TYPE_SHOULDER, LaneStatus.LANE_STATUS_CLOSED),
        arguments(LaneType.LANE_TYPE_BIKE_LANE, LaneStatus.LANE_STATUS_SHIFT_LEFT),
        arguments(LaneType.LANE_TYPE_EXIT_LANE, LaneStatus.LANE_STATUS_MERGE_RIGHT),
        arguments(LaneType.LANE_TYPE_ENTRANCE_RAMP, LaneStatus.LANE_STATUS_ALTERNATING_FLOW));
  }

  @Test
  @DisplayName("LayerMapper: Edge case - Multiple distinct lanes")
  void testLayerMapper_BaseLayerPutDtoToEntity_MultipleLanes() {
    // Given
    BaseLayerPutDto baseLayerPutDto = new BaseLayerPutDto();
    baseLayerPutDto.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_LEFT);
    baseLayerPutDto.setRoadSurfaceType(RoadSurfaceType.PAVED);

    List<LanePutDto> lanes = new ArrayList<>();

    LanePutDto lane1 = new LanePutDto();
    lane1.setId(301L);
    lane1.setLaneType(LaneType.LANE_TYPE_GENERAL);
    lane1.setLaneStatus(LaneStatus.LANE_STATUS_OPEN);
    lanes.add(lane1);

    LanePutDto lane2 = new LanePutDto();
    lane2.setId(302L);
    lane2.setLaneType(LaneType.LANE_TYPE_GENERAL);
    lane2.setLaneStatus(LaneStatus.LANE_STATUS_OPEN);
    lanes.add(lane2);

    LanePutDto lane3 = new LanePutDto();
    lane3.setId(303L);
    lane3.setLaneType(LaneType.LANE_TYPE_SHOULDER);
    lane3.setLaneStatus(LaneStatus.LANE_STATUS_MERGE_LEFT);
    lanes.add(lane3);

    baseLayerPutDto.setLanes(lanes);

    // When
    BaseLayerDbo result = layerMapper.putDtoToEntity(baseLayerPutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo ->
                assertThat(dbo.getVehicleImpact())
                    .isEqualTo(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_LEFT),
            dbo -> assertThat(dbo.getRoadSurfaceType()).isEqualTo(RoadSurfaceType.PAVED));
    assertThat(result.getLanes())
        .as("Lanes with the same details but different ids should remain distinct")
        .hasSize(3)
        .extracting(LaneDbo::getId)
        .containsExactlyInAnyOrder(301L, 302L, 303L);
    assertThat(result.getLanes())
        .extracting(lane -> Map.entry(lane.getLaneType(), lane.getLaneStatus()))
        .containsExactlyInAnyOrder(
            Map.entry(LaneType.LANE_TYPE_GENERAL, LaneStatus.LANE_STATUS_OPEN),
            Map.entry(LaneType.LANE_TYPE_GENERAL, LaneStatus.LANE_STATUS_OPEN),
            Map.entry(LaneType.LANE_TYPE_SHOULDER, LaneStatus.LANE_STATUS_MERGE_LEFT));
  }

  @Test
  @DisplayName("LayerMapper: Input validation - LanePutDto with null ID should be treated as new")
  void testLayerMapper_LanePutDtoToEntity_NullId() {
    // Given
    LanePutDto lanePutDto = new LanePutDto();
    lanePutDto.setId(null);
    lanePutDto.setLaneType(LaneType.LANE_TYPE_PARKING);
    lanePutDto.setLaneStatus(LaneStatus.LANE_STATUS_CLOSED);

    // When
    LaneDbo result = layerMapper.putDtoToDbo(lanePutDto);

    // Then
    assertThat(result)
        .isNotNull()
        .satisfies(
            dbo -> assertThat(dbo.getId()).isNull(),
            dbo -> assertThat(dbo.getLaneType()).isEqualTo(LaneType.LANE_TYPE_PARKING),
            dbo -> assertThat(dbo.getLaneStatus()).isEqualTo(LaneStatus.LANE_STATUS_CLOSED));
  }

  private List<LanePutDto> buildSampleLanePutDtos(int count) {
    List<LanePutDto> lanes = new ArrayList<>();
    LaneType[] laneTypes = {
      LaneType.LANE_TYPE_GENERAL, LaneType.LANE_TYPE_SHOULDER, LaneType.LANE_TYPE_BIKE_LANE
    };
    LaneStatus[] laneStatuses = {
      LaneStatus.LANE_STATUS_OPEN, LaneStatus.LANE_STATUS_CLOSED, LaneStatus.LANE_STATUS_MERGE_LEFT
    };

    for (int i = 0; i < count; i++) {
      LanePutDto lane = new LanePutDto();
      lane.setId((long) (1000 + i));
      lane.setLaneType(laneTypes[i % laneTypes.length]);
      lane.setLaneStatus(laneStatuses[i % laneStatuses.length]);
      lanes.add(lane);
    }

    return lanes;
  }
}
