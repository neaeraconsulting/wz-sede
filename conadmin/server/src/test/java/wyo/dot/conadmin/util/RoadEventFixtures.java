package wyo.dot.conadmin.util;

import static wyo.dot.conadmin.util.CommonProtoFixtures.buildFakeContactInfo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.Nullable;
import net.datafaker.Faker;
import org.jetbrains.annotations.NotNull;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEvent;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.WorkType;
import wyo.dot.conadmin.road_event.service.RoadEventGetDto;
import wyo.dot.conadmin.road_event.service.RoadEventProtoMapper;
import wyo.dot.conadmin.road_event.service.RoadEventPutDto;
import wyo.dot.conadmin.road_event.service.WorkTypeDto;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventPutDto;
import wyo.dot.protobuf.CreateRoadEvent;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.DataHubUpdateSource;
import wyo.dot.protobuf.EventRecurrence;
import wyo.dot.protobuf.FieldDeviceSummary;
import wyo.dot.protobuf.FieldDeviceSummaryArray;
import wyo.dot.protobuf.LineStringGeometry;
import wyo.dot.protobuf.PointGeometry;
import wyo.dot.protobuf.PolygonGeometry;
import wyo.dot.protobuf.RecordingSummary;
import wyo.dot.protobuf.ReportSummary;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.TypeOfWork;
import wyo.dot.protobuf.UpdateRoadEvent;
import wyo.dot.protobuf.WorkTypeName;
import wyo.dot.protobuf.WorkZoneType;

public class RoadEventFixtures {
  private static final Faker faker = new Faker();

  public static RoadEventDbo buildFakeRoadEventDbo(Long id) {
    var dbo = new RoadEventDbo();
    dbo.setId(id);
    dbo.setExternalId(faker.number().randomNumber());
    dbo.setName(faker.lorem().sentence());
    dbo.setDescription(faker.lorem().paragraph());
    dbo.setStatus(faker.options().option(RoadEventStatus.values()));
    dbo.setGeojson(GeoFixtures.buildFakeGeometry());
    dbo.setWorkZoneType(
        faker.options().option(wyo.dot.conadmin.road_event.repo.WorkZoneType.values()));
    dbo.setStartDate(Instant.now().plusSeconds(faker.number().numberBetween(0, 86400)));
    dbo.setEndDate(Instant.now().plusSeconds(faker.number().numberBetween(86400, 172800)));
    dbo.setCreatedAt(Instant.now());
    dbo.setLastUpdatedAt(Instant.now());

    return dbo;
  }

  public static PendingRoadEvent buildFakePendingRoadEvent(Long externalId, Long requestId) {
    var pending = new PendingRoadEvent();
    pending.setExternalId(externalId);
    pending.setRequestId(requestId);
    pending.setProtobufData(new byte[0]);
    pending.setCreatedAt(Instant.now().minusSeconds(faker.number().numberBetween(0, 86400)));
    pending.setLastUpdatedAt(Instant.now());
    return pending;
  }

  public static RoadEventPutDto buildFakeRoadEventPutDto(@Nullable Long id) {
    var dto = new RoadEventPutDto();
    if (id != null) {
      dto.setId(id);
    }
    dto.setName(faker.lorem().sentence());
    dto.setDescription(faker.lorem().paragraph());
    dto.setStatus(faker.options().option(RoadEventStatus.values()));
    // only STATIC and PLANNED_MOVING_AREA supported in the flows this fixture is used for. Moving
    // work zones are processed differently, so they have their own fixtures.
    dto.setWorkZoneType(
        faker
            .options()
            .option(
                wyo.dot.conadmin.road_event.repo.WorkZoneType.STATIC,
                wyo.dot.conadmin.road_event.repo.WorkZoneType.PLANNED_MOVING_AREA));
    dto.setStartDate(faker.timeAndDate().past());
    dto.setEndDate(faker.timeAndDate().future());
    dto.setGeojson(GeoFixtures.buildFakeLineString());

    var workTypes = buildFakeWorkTypeDtos();
    dto.setWorkTypes(workTypes);

    var roadSubEvents = new ArrayList<RoadSubEventPutDto>();
    int numSubEvents = faker.number().numberBetween(1, 4);
    for (int i = 0; i <= numSubEvents; i++) {
      roadSubEvents.add(RoadSubEventFixtures.createRoadSubEventPutDto());
    }
    dto.setRoadSubEvents(roadSubEvents);

    return dto;
  }

  public static RoadEvent buildFakeRoadEvent(
      Long roadEventId,
      @Nullable Long projectId,
      boolean defaultSchedule,
      Iterable<String> deviceIds,
      boolean isMoving) {
    var roadEvent = RoadEvent.newBuilder();
    roadEvent.setId(roadEventId);
    if (projectId != null) {
      roadEvent.setProjectId(projectId);
    }
    if (isMoving) {
      roadEvent.setAreaType(WorkZoneType.WORK_ZONE_TYPE_MOVING);
    } else {
      roadEvent.setAreaType(WorkZoneType.WORK_ZONE_TYPE_STATIC);
    }

    roadEvent.setDescription(faker.lorem().paragraph());
    roadEvent.setName(faker.lorem().word());
    roadEvent.setStartDate(
        CommonProtoFixtures.buildFakeTimestamp(faker.timeAndDate().future().getEpochSecond()));
    roadEvent.setEndDate(
        CommonProtoFixtures.buildFakeTimestamp(faker.timeAndDate().future().getEpochSecond()));
    roadEvent.addAllLinkedFieldDeviceIds(deviceIds);

    if (defaultSchedule) {
      roadEvent.setDefaultSchedule(CommonProtoFixtures.buildFakeEventRecurrence());
    }

    setFakeGeometry(roadEvent);

    var workTypes = new ArrayList<TypeOfWork>();
    var workTypeOpts =
        CommonProtoFixtures.fakeProtoEnumOpts(
            WorkTypeName.values(), faker.number().numberBetween(1, 3));
    for (var workType : workTypeOpts) {
      workTypes.add(
          TypeOfWork.newBuilder()
              .setTypeName(workType)
              .setIsArchitecturalChange(faker.bool().bool())
              .build());
    }
    roadEvent.addAllTypesOfWork(workTypes);

    return roadEvent.build();
  }

  private static void setFakeGeometry(RoadEvent.Builder roadEvent) {
    var geometryType =
        faker
            .options()
            .option(PointGeometry.class, LineStringGeometry.class, PolygonGeometry.class);
    if (geometryType == PointGeometry.class) {
      roadEvent.setPoint(CommonProtoFixtures.buildFakePointGeometry());
    } else if (geometryType == LineStringGeometry.class) {
      roadEvent.setLineString(
          CommonProtoFixtures.buildFakeLineStringGeometry(faker.number().numberBetween(2, 50)));
    } else if (geometryType == PolygonGeometry.class) {
      roadEvent.setPolygon(CommonProtoFixtures.buildFakePolygonGeometry());
    }
  }

  public static CreateRoadEvent buildFakeCreateRoadEvent(
      Long roadEventId,
      ArrayList<RoadSubEvent> roadSubEvents,
      boolean defaultSchedule,
      Iterable<String> deviceIds,
      boolean isMoving) {
    var createRoadEvent = CreateRoadEvent.newBuilder();

    var roadEvent = buildFakeRoadEvent(roadEventId, null, defaultSchedule, deviceIds, isMoving);
    createRoadEvent.setRoadEvent(roadEvent);
    createRoadEvent.addAllRoadSubEvents(roadSubEvents);
    createRoadEvent.setSource(buildFakeDataHubUpdateSource(roadEvent.getId()));

    return createRoadEvent.build();
  }

  public static CreateRoadEvent buildFakeCreateRoadEventWithProjectId(
      @Nullable Long projectId,
      ArrayList<RoadSubEvent> roadSubEvents,
      boolean defaultSchedule,
      Iterable<String> deviceIds) {
    var createRoadEvent = CreateRoadEvent.newBuilder();

    var roadEvent =
        buildFakeRoadEvent(
            faker.number().numberBetween(0, Long.MAX_VALUE),
            projectId,
            defaultSchedule,
            deviceIds,
            false);
    createRoadEvent.setRoadEvent(roadEvent);
    createRoadEvent.addAllRoadSubEvents(roadSubEvents);
    createRoadEvent.setSource(buildFakeDataHubUpdateSource(roadEvent.getId()));

    return createRoadEvent.build();
  }

  public static @NotNull DataHubRoadEventUpdate buildDataHubRoadEventUpdateRoadSubEvents(
      long roadEventId, List<String> deviceIds) {

    // Create road sub events with explicit linking structure
    var roadSubEvents = new ArrayList<RoadSubEvent>();
    RoadSubEvent firstRse = RoadSubEventFixtures.buildFakeRoadSubEvent(roadEventId, false);
    roadSubEvents.add(firstRse);

    RoadSubEvent secondRse = RoadSubEventFixtures.buildFakeRoadSubEvent(roadEventId, false);
    roadSubEvents.add(secondRse);

    RoadSubEvent thirdRse = RoadSubEventFixtures.buildFakeRoadSubEvent(roadEventId, false);
    roadSubEvents.add(thirdRse);

    CreateRoadEvent createRoadEvent =
        RoadEventFixtures.buildFakeCreateRoadEvent(
            roadEventId, roadSubEvents, false, deviceIds, false);

    return DataHubRoadEventUpdate.newBuilder()
        .setCreated(createRoadEvent)
        .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
        .build();
  }

  public static DataHubUpdateSource buildFakeDataHubUpdateSource(Long roadEventId) {
    var source = DataHubUpdateSource.newBuilder();
    var sourceType =
        faker
            .options()
            .option(ReportSummary.class, RecordingSummary.class, FieldDeviceSummaryArray.class);
    if (sourceType == RecordingSummary.class) {
      source.setRecordingSummary(buildFakeRecordingSummary());
    } else if (sourceType == FieldDeviceSummaryArray.class) {
      source.setFieldDeviceSummaries(buildFakeFieldDeviceSummaryArray(roadEventId));
    } else {
      source.setReportSummary(buildFakeReportSummary());
    }
    return source.build();
  }

  private static RecordingSummary buildFakeRecordingSummary() {
    return RecordingSummary.newBuilder()
        .setId(faker.number().numberBetween(1, 1000000))
        .setName(faker.lorem().sentence())
        .setDescription(faker.lorem().paragraph())
        .setLengthMeters(faker.number().numberBetween(0.5, 1000))
        .setPositionAccuracyMeters(faker.number().numberBetween(0.1, 500))
        .setContactInfo(buildFakeContactInfo())
        .setTimestamp(
            CommonProtoFixtures.buildFakeTimestamp(faker.timeAndDate().past().getEpochSecond()))
        .build();
  }

  private static FieldDeviceSummaryArray buildFakeFieldDeviceSummaryArray(Long roadEventId) {
    var fieldDeviceSummaryArray = FieldDeviceSummaryArray.newBuilder();
    for (int i = 0; i < faker.number().numberBetween(0, 5); i++) {
      fieldDeviceSummaryArray.addFieldDeviceSummary(buildFakeFieldDeviceSummary(roadEventId));
    }
    return fieldDeviceSummaryArray.build();
  }

  private static FieldDeviceSummary buildFakeFieldDeviceSummary(Long roadEventId) {
    var fieldDevice =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId).build();
    return FieldDeviceSummary.newBuilder()
        .setId(faker.number().numberBetween(1, 1000000))
        .setDevice(fieldDevice)
        .setUpdateDate(
            CommonProtoFixtures.buildFakeTimestamp(faker.timeAndDate().past().getEpochSecond()))
        .build();
  }

  private static ReportSummary buildFakeReportSummary() {
    return ReportSummary.newBuilder()
        .setId(faker.number().numberBetween(1, 1000000))
        .setDescription(faker.lorem().paragraph())
        .setContactInfo(buildFakeContactInfo())
        .setTimestamp(
            CommonProtoFixtures.buildFakeTimestamp(faker.timeAndDate().past().getEpochSecond()))
        .build();
  }

  public static UpdateRoadEvent.Builder buildFakeRoadEventUpdated(
      RoadEventDbo originalRoadEvent,
      @Nullable EventRecurrence newRecurrence,
      int numToDelete,
      RoadSubEventMapper roadSubEventMapper,
      RoadEventProtoMapper roadEventProtoMapper) {
    var updatedRoadEventBuilder = RoadEvent.newBuilder().setId(originalRoadEvent.getExternalId());
    setFakeGeometry(updatedRoadEventBuilder);
    updatedRoadEventBuilder.setStartDate(
        CommonProtoFixtures.buildFakeTimestamp(faker.timeAndDate().future().getEpochSecond()));
    updatedRoadEventBuilder.setEndDate(
        CommonProtoFixtures.buildFakeTimestamp(
            faker.timeAndDate().future().plusSeconds(386400).getEpochSecond()));
    updatedRoadEventBuilder.setStatus(
        roadEventProtoMapper.dboToProtoActiveStatus(originalRoadEvent.getStatus()));
    updatedRoadEventBuilder.setAreaType(
        roadEventProtoMapper.dboToProtoWzType(originalRoadEvent.getWorkZoneType()));

    // Use a new random name/description sometimes to simulate a real update in tests that care.
    if (faker.bool().bool()) {
      updatedRoadEventBuilder.setName(faker.lorem().sentence());
      updatedRoadEventBuilder.setDescription(faker.lorem().paragraph());
    } else {
      updatedRoadEventBuilder.setName(originalRoadEvent.getName());
      updatedRoadEventBuilder.setDescription(originalRoadEvent.getDescription());
    }

    // Preserve projectId if present
    if (originalRoadEvent.getProject() != null && originalRoadEvent.getProject().getKey() != null) {
      updatedRoadEventBuilder.setProjectId(originalRoadEvent.getProject().getKey());
    }

    // Optionally set a new recurrence when provided by the caller (some tests pass this).
    if (newRecurrence != null) {
      updatedRoadEventBuilder.setDefaultSchedule(newRecurrence);
    }

    // Update existing road sub events (keep some of the original ones)
    var roadSubEvents = new ArrayList<RoadSubEvent>();
    int existingCount = originalRoadEvent.getRoadSubEvents().size();

    // Calculate how many to keep (total - numToDelete), but at least 0
    int numToKeep = Math.max(0, existingCount - numToDelete);

    // Keep the first numToKeep road sub events and modify them slightly to simulate updates
    var originalSubEvents = new ArrayList<>(originalRoadEvent.getRoadSubEvents());
    for (int i = 0; i < numToKeep; i++) {
      var orig = originalSubEvents.get(i);
      var modified = roadSubEventMapper.dboToProto(orig).toBuilder();

      var geometryType =
          faker
              .options()
              .option(PointGeometry.class, LineStringGeometry.class, PolygonGeometry.class);
      if (geometryType == PointGeometry.class) {
        modified.setPoint(CommonProtoFixtures.buildFakePointGeometry());
      } else if (geometryType == LineStringGeometry.class) {
        modified.setLineString(
            CommonProtoFixtures.buildFakeLineStringGeometry(faker.number().numberBetween(2, 50)));
      } else if (geometryType == PolygonGeometry.class) {
        modified.setPolygon(CommonProtoFixtures.buildFakePolygonGeometry());
      }

      var builtModified = modified.build();
      roadSubEvents.add(builtModified);
    }

    // Create new road sub events (these will be added)
    int toCreate = faker.number().numberBetween(3, 10);
    for (int i = 0; i < toCreate; i++) {
      var newRse = RoadSubEventFixtures.buildFakeRoadSubEvent(originalRoadEvent.getId(), false);
      roadSubEvents.add(newRse);
    }

    // Build the final UpdateRoadEvent including a source so the service persists the update source
    // in tests.
    var updateBuilder = UpdateRoadEvent.newBuilder().setRoadEvent(updatedRoadEventBuilder);

    // Attach a source derived from the original external id (fixtures create a source)
    updateBuilder.setSource(buildFakeDataHubUpdateSource(originalRoadEvent.getId()));

    // Add all road sub events (both new creates and modified existing ones)

    if (!roadSubEvents.isEmpty()) {
      updateBuilder.addAllRoadSubEvents(roadSubEvents);
    }

    return updateBuilder;
  }

  public static @NotNull RoadEventPutDto buildFakeRoadEventPutDtoFromExisting(
      @NotNull RoadEventGetDto roadEvent) {
    var update = new RoadEventPutDto();
    update.setId(roadEvent.getId());
    update.setExternalId(roadEvent.getExternalId());
    update.setName(faker.lorem().sentence());
    update.setDescription(faker.lorem().paragraph());
    update.setStatus(faker.options().option(RoadEventStatus.values()));
    update.setWorkZoneType(
        faker.options().option(wyo.dot.conadmin.road_event.repo.WorkZoneType.values()));
    update.setStartDate(faker.timeAndDate().past());
    update.setEndDate(faker.timeAndDate().future());
    update.setGeojson(GeoFixtures.buildFakeLineString());

    var workTypes = buildFakeWorkTypeDtos();
    update.setWorkTypes(workTypes);

    ArrayList<RoadSubEventPutDto> updatedSubEvents =
        new ArrayList<>(roadEvent.getRoadSubEvents().size());
    for (var subEvent : roadEvent.getRoadSubEvents()) {
      var updatedSubEvent = RoadSubEventFixtures.buildFakeRoadSubEventUpdate(subEvent);
      updatedSubEvents.add(updatedSubEvent);
    }
    update.setRoadSubEvents(updatedSubEvents);

    return update;
  }

  private static @NotNull ArrayList<WorkTypeDto> buildFakeWorkTypeDtos() {
    var workTypes = new ArrayList<WorkTypeDto>();
    var workTypeOpts =
        faker.options().subset(faker.number().numberBetween(1, 3), WorkType.values());
    for (var workTypeOpt : workTypeOpts) {
      var workType = new WorkTypeDto();
      workType.setCode(workTypeOpt);
      workType.setArchitecturalChange(faker.bool().bool());
      workTypes.add(workType);
    }
    return workTypes;
  }

  private static final AtomicLong DETERMINISTIC_EXTERNAL_ID = new AtomicLong(10_000_000L);

  /**
   * Deterministic RoadEventPutDto builder.
   * Opt-in replacement for tests that need stable, debuggable fixtures.
   *
   * <p>Does NOT modify any existing random fixture methods.</p>
   */
  public static DeterministicRoadEventPutDtoBuilder deterministicRoadEventPutDto(Clock clock) {
    return new DeterministicRoadEventPutDtoBuilder(clock);
  }

  public static final class DeterministicRoadEventPutDtoBuilder {
    private final Clock clock;

    private Long id;
    private Long externalId = null;

    private String name = "Road Event";
    private String description = "Road Event Description";
    private RoadEventStatus status = RoadEventStatus.ACTIVE;
    private wyo.dot.conadmin.road_event.repo.WorkZoneType workZoneType =
        wyo.dot.conadmin.road_event.repo.WorkZoneType.STATIC;

    private Instant startDate;
    private Instant endDate;

    private final List<RoadSubEventPutDto> roadSubEvents = new ArrayList<>();
    private List<Long> townIds = new ArrayList<>();

    private DeterministicRoadEventPutDtoBuilder(Clock clock) {
      this.clock = clock;
      this.startDate = clock.instant().minus(Duration.ofDays(1));
      this.endDate = clock.instant().plus(Duration.ofDays(1));

      // Default: one enabled base-layer sub-event with no traffic impact
      this.roadSubEvents.add(
          RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
              .disabled(false)
              .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
              .build());
    }

    public DeterministicRoadEventPutDtoBuilder id(@Nullable Long id) {
      this.id = id;
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder externalId(Long externalId) {
      this.externalId = externalId;
      return this;
    }

    /** Useful when a test needs a unique external id at the DTO level. */
    public DeterministicRoadEventPutDtoBuilder withUniqueExternalId() {
      this.externalId = DETERMINISTIC_EXTERNAL_ID.getAndIncrement();
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder name(String name) {
      this.name = name;
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder description(String description) {
      this.description = description;
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder status(RoadEventStatus status) {
      this.status = status;
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder startDate(Instant startDate) {
      this.startDate = startDate;
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder endDate(@Nullable Instant endDate) {
      this.endDate = endDate;
      return this;
    }

    /** Replace sub-events entirely (keeps the test explicit). */
    public DeterministicRoadEventPutDtoBuilder roadSubEvents(List<RoadSubEventPutDto> subEvents) {
      this.roadSubEvents.clear();
      this.roadSubEvents.addAll(subEvents);
      return this;
    }

    /** Convenience for the common single-sub-event cases. */
    public DeterministicRoadEventPutDtoBuilder roadSubEvent(RoadSubEventPutDto subEvent) {
      this.roadSubEvents.clear();
      this.roadSubEvents.add(subEvent);
      return this;
    }

    public DeterministicRoadEventPutDtoBuilder townIds(List<Long> townIds) {
      this.townIds = townIds;
      return this;
    }

    public RoadEventPutDto build() {
      var dto = new RoadEventPutDto();

      if (id != null) {
        dto.setId(id);
      }
      dto.setExternalId(externalId);

      dto.setName(name);
      dto.setDescription(description);
      dto.setStatus(status);
      dto.setWorkZoneType(workZoneType);

      dto.setStartDate(startDate);
      dto.setEndDate(endDate);

      // Geometry isn't important for most tests; leave as-is (existing helper).
      dto.setGeojson(GeoFixtures.buildFakeLineString());

      // Work types: tests that care can still override after build()
      dto.setWorkTypes(new ArrayList<>());

      dto.setRoadSubEvents(new ArrayList<>(roadSubEvents));
      dto.setTownIds(new ArrayList<>(townIds));
      return dto;
    }
  }
}
