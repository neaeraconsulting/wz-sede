package wyo.dot.conadmin.util;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.datafaker.Faker;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.layer.service.BaseLayerPutDto;
import wyo.dot.conadmin.road_sub_event.layer.service.SpeedReductionLayerPutDto;
import wyo.dot.conadmin.road_sub_event.layer.service.WorkerPresenceLayerPutDto;
import wyo.dot.conadmin.road_sub_event.repo.EventType;
import wyo.dot.conadmin.road_sub_event.repo.SurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceConfidence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceMethod;
import wyo.dot.conadmin.road_sub_event.service.CardinalDirectionDto;
import wyo.dot.conadmin.road_sub_event.service.LanePutDto;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventGetDto;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventPutDto;
import wyo.dot.protobuf.Lane;
import wyo.dot.protobuf.LaneStatus;
import wyo.dot.protobuf.LaneType;
import wyo.dot.protobuf.LineStringGeometry;
import wyo.dot.protobuf.MarkedLocationType;
import wyo.dot.protobuf.PointGeometry;
import wyo.dot.protobuf.PolygonGeometry;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.RoadwayDirection;
import wyo.dot.protobuf.WorkerPresenceDefinition;

public class RoadSubEventFixtures {
  private static final Faker faker = new Faker();

  public static RoadSubEventPutDto createRoadSubEventPutDto() {
    var rse = new RoadSubEventPutDto();

    rse.setEventType(faker.options().option(EventType.values()));
    rse.setRoute(faker.text().text(1, 8, true));
    rse.setRoute(faker.address().buildingNumber());
    rse.setCommonRouteNames(List.of(faker.address().streetName(), faker.address().streetName()));
    rse.setMilePostStart(BigDecimal.valueOf(faker.number().randomDouble(3, 0, 500)));
    rse.setMilePostEnd(BigDecimal.valueOf(faker.number().randomDouble(3, 0, 500)));
    rse.setSurfaceTypes(
        faker.options().subset(faker.number().numberBetween(0, 3), SurfaceType.values()).stream()
            .toList());
    rse.setDisabled(faker.bool().bool());
    rse.setGeojson(GeoFixtures.buildFakeLineString());
    rse.setCardinalDirection(faker.options().option(CardinalDirectionDto.values()));
    rse.setStartLocationType(
        faker.options().option(wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType.values()));
    rse.setEndLocationType(
        faker.options().option(wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType.values()));

    // Optional fields set conditionally
    if (faker.bool().bool()) {
      rse.setDisabledAt(faker.timeAndDate().past(30, java.util.concurrent.TimeUnit.DAYS));
    }

    // Layer configuration
    LayerType layerType = faker.options().option(LayerType.values());
    rse.setLayerType(layerType);

    switch (rse.getLayerType()) {
      case BASE -> rse.setBaseLayer(createBaseLayerDto());
      case SPEED_REDUCTION -> rse.setSpeedReductionLayer(createSpeedReductionLayerDto());
      case WORKER_PRESENCE -> rse.setWorkerPresenceLayer(createWorkerPresenceLayerDto());
      default ->
          throw new RuntimeException("Unknown road sub event layer type: " + rse.getLayerType());
    }
    return rse;
  }

  public static WorkerPresenceLayerPutDto createWorkerPresenceLayerDto() {
    var layer = new WorkerPresenceLayerPutDto();
    layer.setAreWorkersPresent(faker.bool().bool());
    layer.setWorkerPresenceDefinition(faker.options().option(WorkerPresence.values()));
    layer.setWorkerPresenceMethod(faker.options().option(WorkerPresenceMethod.values()));
    layer.setWorkerPresenceConfidence(faker.options().option(WorkerPresenceConfidence.values()));
    layer.setLastConfirmedDate(faker.timeAndDate().past(7, java.util.concurrent.TimeUnit.DAYS));
    return layer;
  }

  public static SpeedReductionLayerPutDto createSpeedReductionLayerDto() {
    var layer = new SpeedReductionLayerPutDto();
    layer.setReducedSpeedLimitMph(faker.number().numberBetween(25, 65));
    return layer;
  }

  public static BaseLayerPutDto createBaseLayerDto() {
    var layer = new BaseLayerPutDto();
    layer.setVehicleImpact(faker.options().option(VehicleImpact.values()));
    layer.setRoadSurfaceType(faker.options().option(RoadSurfaceType.values()));
    layer.setLanes(buildFakeLanePutDtos());
    return layer;
  }

  public static RoadSubEvent buildFakeRoadSubEvent(Long roadEventId, boolean defaultSchedule) {
    var rse = getBaseRoadSubEventBuilder(roadEventId);

    if (!defaultSchedule) {
      rse.setSchedule(CommonProtoFixtures.buildFakeEventRecurrence());
    }

    RoadSubEvent.LayerCase layerCase =
        faker.options().option(CommonProtoFixtures.fakeProtoEnum(RoadSubEvent.LayerCase.values()));
    switch (layerCase) {
      case BASE_LAYER -> rse.setBaseLayer(buildFakeBaseLayer());
      case SPEED_REDUCTION_LAYER -> rse.setSpeedReductionLayer(buildFakeSpeedReductionLayer());
      case WORKER_PRESENCE_LAYER -> rse.setWorkerPresenceLayer(buildFakeWorkerPresenceLayer());
      case LAYER_NOT_SET -> throw new IllegalStateException("Unexpected value: " + layerCase);
    }

    var geometryType =
        faker
            .options()
            .option(PointGeometry.class, LineStringGeometry.class, PolygonGeometry.class);
    if (geometryType == PointGeometry.class) {
      rse.setPoint(CommonProtoFixtures.buildFakePointGeometry());
    } else if (geometryType == LineStringGeometry.class) {
      rse.setLineString(
          CommonProtoFixtures.buildFakeLineStringGeometry(faker.number().numberBetween(2, 50)));
    } else if (geometryType == PolygonGeometry.class) {
      rse.setPolygon(CommonProtoFixtures.buildFakePolygonGeometry());
    }

    return rse.build();
  }

  /**
   * Constructs and returns a builder instance of a RoadSubEvent with predefined attributes
   * including ID, road event ID, direction, road names, cross streets, mileposts, route ID,
   * and optionally start/end location types.
   *
   * @param roadEventId the ID of the associated road event
   * @return a builder for a RoadSubEvent with predefined attributes
   */
  private static RoadSubEvent.Builder getBaseRoadSubEventBuilder(Long roadEventId) {
    var rse =
        RoadSubEvent.newBuilder()
            .setId(faker.number().numberBetween(1, 1000000))
            .setRoadEventId(roadEventId)
            .setDirection(CommonProtoFixtures.fakeProtoEnum(RoadwayDirection.values()))
            .addRoadNames(
                faker
                    .name()
                    .lastName()) // we only support one road name per RSE for now, but this may
            // change
            .setBeginningCrossStreet(faker.address().streetName())
            .setEndingCrossStreet(faker.address().streetName())
            .setBeginningMilepost(faker.number().randomDouble(2, 0, 501))
            .setEndingMilepost(faker.number().randomDouble(2, 0, 501))
            // 08/24/2025 Restrictions not yet implemented in either Datahub or ConAdmin
            // .setSurfaceType(CommonProtoFixtures.fakeProtoEnum(RoadSurfaceType.values()))
            .setRouteId(faker.address().buildingNumber());

    // start/end location types are optional, so only set them optionally
    if (faker.bool().bool()) {
      rse.setStartLocationType(CommonProtoFixtures.fakeProtoEnum(MarkedLocationType.values()));
      rse.setEndLocationType(CommonProtoFixtures.fakeProtoEnum(MarkedLocationType.values()));
    }

    if (faker.bool().bool()) {
      rse.setBbox(CommonProtoFixtures.buildFakeBoundingBox());
    }

    return rse;
  }

  public static RoadSubEvent.BaseLayer buildFakeBaseLayer() {
    var baseLayer =
        RoadSubEvent.BaseLayer.newBuilder()
            .setVehicleImpact(
                CommonProtoFixtures.fakeProtoEnum(wyo.dot.protobuf.VehicleImpact.values()))
            .setSurfaceType(
                CommonProtoFixtures.fakeProtoEnum(wyo.dot.protobuf.RoadSurfaceType.values()));

    var lanes = buildFakeLanes();
    baseLayer.addAllLanes(lanes);

    // Add fake restrictions (if we find a use for Restriction enum/proto)
    return baseLayer.build();
  }

  static RoadSubEvent.SpeedReductionLayer buildFakeSpeedReductionLayer() {
    return RoadSubEvent.SpeedReductionLayer.newBuilder()
        .setReducedSpeedLimitKph(faker.number().numberBetween(25, 80))
        .build();
  }

  static RoadSubEvent.WorkerPresenceLayer buildFakeWorkerPresenceLayer() {
    return RoadSubEvent.WorkerPresenceLayer.newBuilder()
        .setWorkerPresence(buildFakeWorkerPresence())
        .build();
  }

  private static Iterable<Lane> buildFakeLanes() {
    var lanes = new ArrayList<Lane>();
    for (int i = 0; i < faker.number().numberBetween(0, 3); i++) {
      var lane =
          Lane.newBuilder()
              .setLaneOrder(i)
              .setStatus(CommonProtoFixtures.fakeProtoEnum(LaneStatus.values()))
              .setType(CommonProtoFixtures.fakeProtoEnum(LaneType.values()))
              .build();
      lanes.add(lane);
    }
    return lanes;
  }

  public static LanePutDto buildDefaultLanePutDto() {
    var lane = new LanePutDto();
    lane.setLaneType(wyo.dot.conadmin.road_sub_event.repo.LaneType.LANE_TYPE_GENERAL);
    lane.setLaneStatus(wyo.dot.conadmin.road_sub_event.repo.LaneStatus.LANE_STATUS_OPEN);
    return lane;
  }

  private static List<LanePutDto> buildFakeLanePutDtos() {
    var lanes = new ArrayList<LanePutDto>();
    for (int i = 0; i < faker.number().numberBetween(1, 4); i++) {
      var lane = new LanePutDto();
      lane.setLaneType(
          faker.options().option(wyo.dot.conadmin.road_sub_event.repo.LaneType.values()));
      lane.setLaneStatus(
          faker.options().option(wyo.dot.conadmin.road_sub_event.repo.LaneStatus.values()));
      lanes.add(lane);
    }
    return lanes;
  }

  private static wyo.dot.protobuf.WorkerPresence buildFakeWorkerPresence() {
    var workerPresenceDef = CommonProtoFixtures.fakeProtoEnum(WorkerPresenceDefinition.values());

    boolean areWorkersPresent;
    switch (workerPresenceDef) {
      case WORKER_PRESENCE_DEFINITION_UNKNOWN,
              UNRECOGNIZED,
              WORKER_PRESENCE_DEFINITION_FIXED_EQUIPMENT_IN_WORK_ZONE,
              WORKER_PRESENCE_DEFINITION_MOBILE_EQUIPMENT_IN_WORK_ZONE_NOT_MOVING,
              WORKER_PRESENCE_DEFINITION_MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING ->
          areWorkersPresent = false;
      case WORKER_PRESENCE_DEFINITION_WORKERS_IN_WORK_ZONE_WORKING,
              WORKER_PRESENCE_DEFINITION_HUMANS_IN_RIGHT_OF_WAY,
              WORKER_PRESENCE_DEFINITION_HUMANS_BEHIND_BARRIER,
              WORKER_PRESENCE_DEFINITION_WORKERS_IN_WORK_ZONE_NOT_WORKING ->
          areWorkersPresent = true;
      default -> areWorkersPresent = faker.bool().bool();
    }

    return wyo.dot.protobuf.WorkerPresence.newBuilder()
        .setAreWorkersPresent(areWorkersPresent)
        .setDefinition(workerPresenceDef)
        .setMethod(
            CommonProtoFixtures.fakeProtoEnum(wyo.dot.protobuf.WorkerPresenceMethod.values()))
        .setWorkerPresenceLastConfirmedDate(
            CommonProtoFixtures.buildFakeTimestamp(
                faker.timeAndDate().past(1, TimeUnit.HOURS).getEpochSecond()))
        .setConfidence(
            CommonProtoFixtures.fakeProtoEnum(wyo.dot.protobuf.WorkerPresenceConfidence.values()))
        .build();
  }

  public static RoadSubEventPutDto buildFakeRoadSubEventUpdate(RoadSubEventGetDto existing) {
    var update = createRoadSubEventPutDto();
    update.setId(existing.getId());
    update.setExternalId(existing.getExternalId());
    switch (existing.getLayerType()) {
      case BASE -> {
        BaseLayerPutDto baseLayer = update.getBaseLayer();
        if (baseLayer == null) {
          baseLayer = new BaseLayerPutDto();
          baseLayer.setLanes(new ArrayList<>());
          baseLayer.setVehicleImpact(existing.getBaseLayer().getVehicleImpact());
          baseLayer.setRoadSurfaceType(existing.getBaseLayer().getRoadSurfaceType());
        } else {
          baseLayer.getLanes().clear();
        }
        baseLayer.setId(existing.getBaseLayer().getId());
        for (var lane : existing.getBaseLayer().getLanes()) {
          var lanePut = new LanePutDto();
          lanePut.setId(lane.getId());
          lanePut.setLaneType(lane.getLaneType());
          lanePut.setLaneStatus(lane.getLaneStatus());
          baseLayer.getLanes().add(lanePut);
        }
        update.setLayerType(existing.getLayerType());
        update.setBaseLayer(baseLayer);
        update.setWorkerPresenceLayer(null);
        update.setSpeedReductionLayer(null);
      }
      case SPEED_REDUCTION -> {
        var speedLayer = new SpeedReductionLayerPutDto();
        speedLayer.setId(existing.getSpeedReductionLayer().getId());
        speedLayer.setReducedSpeedLimitMph(faker.number().numberBetween(10, 75));
        update.setSpeedReductionLayer(speedLayer);
        update.setBaseLayer(null);
        update.setWorkerPresenceLayer(null);
      }
      case WORKER_PRESENCE -> {
        var workerPresence = new WorkerPresenceLayerPutDto();
        workerPresence.setId(existing.getWorkerPresenceLayer().getId());
        workerPresence.setAreWorkersPresent(faker.bool().bool());
        workerPresence.setWorkerPresenceConfidence(
            faker.options().option(WorkerPresenceConfidence.values()));
        workerPresence.setWorkerPresenceDefinition(faker.options().option(WorkerPresence.values()));
        workerPresence.setLastConfirmedDate(Instant.now());
        workerPresence.setWorkerPresenceMethod(
            faker.options().option(WorkerPresenceMethod.values()));
        update.setWorkerPresenceLayer(workerPresence);
        update.setBaseLayer(null);
        update.setSpeedReductionLayer(null);
      }
    }
    return update;
  }

  // Deterministic external id generator for tests that need stable & unique ids.
  private static final AtomicLong DETERMINISTIC_EXTERNAL_ID = new AtomicLong(1_000_000L);

  /**
   * Deterministic RoadSubEventPutDto builder.
   * Opt-in replacement for tests that need stable, debuggable fixtures.
   *
   * <p>Does NOT modify any existing random fixture methods.</p>
   */
  public static DeterministicRoadSubEventPutDtoBuilder deterministicRoadSubEventPutDto(
      Clock clock) {
    return new DeterministicRoadSubEventPutDtoBuilder(clock);
  }

  public static final class DeterministicRoadSubEventPutDtoBuilder {
    private final Clock clock;

    private Long id;
    private Long externalId = DETERMINISTIC_EXTERNAL_ID.getAndIncrement();
    private boolean disabled = false;

    private final EventType eventType = EventType.HIGHWAY;
    private String route = "I80";
    private List<String> commonRouteNames = new ArrayList<>(Arrays.asList("I80"));
    private final BigDecimal milePostStart = BigDecimal.valueOf(100.000);
    private final BigDecimal milePostEnd = BigDecimal.valueOf(101.000);
    private CardinalDirectionDto cardinalDirection = CardinalDirectionDto.EASTBOUND;
    private wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType startLocationType =
        wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType.UNKNOWN;
    private wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType endLocationType =
        wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType.UNKNOWN;

    private LayerType layerType = LayerType.BASE;
    private VehicleImpact vehicleImpact = VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN;
    private RoadSurfaceType roadSurfaceType = RoadSurfaceType.PAVED;
    private wyo.dot.conadmin.road_sub_event.repo.LaneStatus laneStatus =
        wyo.dot.conadmin.road_sub_event.repo.LaneStatus.LANE_STATUS_OPEN;
    private Integer reducedSpeedLimitMph = null;
    private Boolean areWorkersPresent = false;
    private BigDecimal delayCode = null;

    private DeterministicRoadSubEventPutDtoBuilder(Clock clock) {
      this.clock = clock;
    }

    public DeterministicRoadSubEventPutDtoBuilder id(Long id) {
      this.id = id;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder externalId(Long externalId) {
      this.externalId = externalId;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder route(String route) {
      this.route = route;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder cardinalDirection(
        CardinalDirectionDto cardinalDirection) {
      this.cardinalDirection = cardinalDirection;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder commonRouteNames(List<String> commonRouteNames) {
      this.commonRouteNames = commonRouteNames;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder commonRouteName(String commonRouteName) {
      this.commonRouteNames = Collections.singletonList(commonRouteName);
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder disabled(boolean disabled) {
      this.disabled = disabled;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder baseImpact(VehicleImpact impact) {
      this.layerType = LayerType.BASE;
      this.vehicleImpact = impact;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder speedReductionMph(int mph) {
      this.layerType = LayerType.SPEED_REDUCTION;
      this.reducedSpeedLimitMph = mph;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder workersPresent(boolean present) {
      this.layerType = LayerType.WORKER_PRESENCE;
      this.areWorkersPresent = present;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder delayCode(BigDecimal delayCode) {
      this.delayCode = delayCode;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder surfaceType(RoadSurfaceType surfaceType) {
      this.roadSurfaceType = surfaceType;
      return this;
    }

    public DeterministicRoadSubEventPutDtoBuilder laneStatus(
        wyo.dot.conadmin.road_sub_event.repo.LaneStatus laneStatus) {
      this.layerType = LayerType.BASE;
      this.laneStatus = laneStatus;
      return this;
    }

    public RoadSubEventPutDto build() {
      var dto = new RoadSubEventPutDto();

      dto.setId(id);
      dto.setExternalId(externalId);

      dto.setEventType(eventType);
      dto.setRoute(route);
      dto.setCommonRouteNames(commonRouteNames);
      dto.setMilePostStart(milePostStart);
      dto.setMilePostEnd(milePostEnd);
      dto.setDisabled(disabled);

      // Geometry is not relevant for most tests; keep the existing helper.
      dto.setGeojson(GeoFixtures.buildFakeLineString());

      dto.setCardinalDirection(cardinalDirection);
      dto.setStartLocationType(startLocationType);
      dto.setEndLocationType(endLocationType);
      dto.setDelayCode(delayCode);

      // Layer configuration (fully deterministic)
      dto.setLayerType(layerType);
      switch (layerType) {
        case BASE -> {
          var base = new BaseLayerPutDto();
          base.setVehicleImpact(vehicleImpact);
          base.setRoadSurfaceType(roadSurfaceType);
          var lane = buildDefaultLanePutDto();
          lane.setLaneStatus(laneStatus);
          base.setLanes(new ArrayList<>(List.of(lane)));
          dto.setBaseLayer(base);
          dto.setSpeedReductionLayer(null);
          dto.setWorkerPresenceLayer(null);
        }
        case SPEED_REDUCTION -> {
          var speed = new SpeedReductionLayerPutDto();
          speed.setReducedSpeedLimitMph(reducedSpeedLimitMph);
          dto.setSpeedReductionLayer(speed);
          dto.setBaseLayer(null);
          dto.setWorkerPresenceLayer(null);
        }
        case WORKER_PRESENCE -> {
          var worker = new WorkerPresenceLayerPutDto();
          worker.setAreWorkersPresent(areWorkersPresent);
          worker.setLastConfirmedDate(clock.instant());
          // keep other fields null unless a test cares
          dto.setWorkerPresenceLayer(worker);
          dto.setBaseLayer(null);
          dto.setSpeedReductionLayer(null);
        }
      }

      return dto;
    }
  }
}
