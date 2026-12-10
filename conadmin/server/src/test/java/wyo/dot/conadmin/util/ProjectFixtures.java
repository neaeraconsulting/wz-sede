package wyo.dot.conadmin.util;

import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;
import net.datafaker.Faker;
import wyo.dot.conadmin.contact.service.ContactPutDto;
import wyo.dot.conadmin.contractor.ContractorPutDto;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.service.ProjectGetDto;
import wyo.dot.conadmin.project.service.ProjectPutDto;
import wyo.dot.conadmin.project.service.ProjectStatusDto;
import wyo.dot.conadmin.project_contacts.service.ProjectContactPutDto;
import wyo.dot.protobuf.Project;
import wyo.dot.protobuf.conadmin.ProjectCreated;
import wyo.dot.protobuf.conadmin.ProjectRemoved;
import wyo.dot.protobuf.conadmin.ProjectUpdated;

public class ProjectFixtures {
  private static final Faker faker = new Faker();
  private static final DateTimeFormatter yyyyMMdd =
      new DateTimeFormatterBuilder()
          .parseLenient()
          .parseCaseInsensitive()
          .appendPattern("yyyyMMdd")
          .toFormatter();

  public static ProjectPutDto buildFakeProjectPutDtoFromExisting(ProjectGetDto existing) {
    var updated = buildFakeProjectPutDto(existing.getId());
    updated.setRoadEvent(
        RoadEventFixtures.buildFakeRoadEventPutDtoFromExisting(existing.getRoadEvent()));

    return updated;
  }

  public static ProjectPutDto buildFakeProjectPutDto(@NotNull Long id) {
    var request = new ProjectPutDto();
    request.setId(id);
    request.setName(faker.name().fullName());
    request.setDescription(faker.lorem().paragraph());
    request.setStatus(faker.options().option(ProjectStatusDto.values()));
    request.setNotes(faker.lorem().sentence());
    request.setHyperlink(URI.create(faker.internet().url()));
    request.setStartAt(faker.timeAndDate().future().atOffset(ZoneOffset.UTC).toLocalDate());
    request.setEndAt(faker.timeAndDate().future().atOffset(ZoneOffset.UTC).toLocalDate());
    request.setNumber(faker.internet().uuid());
    request.setContacts(new ArrayList<>()); // Tests that need contacts should set them explicitly
    request.setRoadEvent(RoadEventFixtures.buildFakeRoadEventPutDto(null));
    return request;
  }

  public static ProjectContactPutDto buildFakeProjectContactPutDto() {
    var dto = new ProjectContactPutDto();
    dto.setContact(buildFakeContactPutDto());
    return dto;
  }

  public static ContactPutDto buildFakeContactPutDto() {
    var dto = new ContactPutDto();
    dto.setFirstName(faker.name().firstName());
    dto.setLastName(faker.name().lastName());
    dto.setEmail(faker.internet().emailAddress());
    dto.setPhone(faker.phoneNumber().phoneNumber());
    dto.setActive(true);
    return dto;
  }

  public static ProjectDbo getProjectDbo(OffsetDateTime startDate, OffsetDateTime completionDate) {
    var project = new ProjectDbo();
    project.setKey(faker.number().randomNumber());
    project.setProjectNumber(faker.internet().uuid());
    project.setName(faker.name().fullName());
    project.setDescription(faker.lorem().paragraph());
    project.setDistricts("-----");
    project.setHyperlink(faker.internet().url());
    project.setStatus(faker.options().option("A", "S"));
    project.setCreatedAt(faker.timeAndDate().past());
    project.setLastUpdated(faker.timeAndDate().past());
    project.setStartDate(faker.timeAndDate().past().toString());
    project.setCompletionDate(yyyyMMdd.format(completionDate.toLocalDate()));
    project.setTmcNotes(faker.lorem().paragraph());
    project.setStartDate(yyyyMMdd.format(startDate.toLocalDate()));
    return project;
  }

  public static ProjectCreated buildFakeCreatedEvent() {
    return ProjectCreated.newBuilder().setProject(buildFakeProjectProto()).build();
  }

  private static Project buildFakeProjectProto() {
    var projectId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var epochSeconds = Instant.now().getEpochSecond();
    var baseTimestamp = CommonProtoFixtures.buildFakeTimestamp(epochSeconds);
    var timeIncrement = faker.number().numberBetween(10, 1000000);
    var startDate = CommonProtoFixtures.buildFakeTimestamp(epochSeconds + timeIncrement);
    var endDate =
        CommonProtoFixtures.buildFakeTimestamp(epochSeconds + timeIncrement + timeIncrement);
    return Project.newBuilder()
        .setId(projectId)
        .setName(faker.lorem().sentence())
        .setDescription(faker.lorem().paragraph())
        .setActiveStatus(CommonProtoFixtures.fakeProtoEnum(Project.ProjectActiveStatus.values()))
        .setCreationDate(baseTimestamp)
        .setStartDate(startDate)
        .setEndDate(endDate)
        .build();
  }

  public static ProjectUpdated buildFakeUpdatedEvent() {
    return ProjectUpdated.newBuilder().setProject(buildFakeProjectProto()).build();
  }

  public static ProjectRemoved buildFakeRemovedEvent() {
    return ProjectRemoved.newBuilder()
        .setProjectId(faker.number().numberBetween(0, Long.MAX_VALUE))
        .build();
  }

  private static final AtomicLong DETERMINISTIC_PROJECT_NUMBER_SEQ = new AtomicLong(1_000L);

  /**
   * Deterministic ProjectPutDto builder.
   * Opt-in replacement for tests that need stable, debuggable fixtures.
   *
   * <p>Does NOT modify any existing random fixture methods.</p>
   */
  public static DeterministicProjectPutDtoBuilder deterministicProjectPutDto(Clock clock) {
    return new DeterministicProjectPutDtoBuilder(clock);
  }

  public static final class DeterministicProjectPutDtoBuilder {
    private final Clock clock;

    private Long id = null;
    private String name = "Project Name";
    private String description = "Project Description";
    private ProjectStatusDto status = ProjectStatusDto.ACTIVE;
    private String notes = "Project Notes";
    private URI hyperlink = URI.create("https://example.invalid/project");
    private LocalDate startAt;
    private LocalDate endAt;
    private String number;

    private ContractorPutDto contractor = null;
    private final ArrayList<ProjectContactPutDto> contacts = new ArrayList<>();

    private wyo.dot.conadmin.road_event.service.RoadEventPutDto roadEvent;

    private DeterministicProjectPutDtoBuilder(Clock clock) {
      this.clock = clock;

      var now = OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC);
      this.startAt = now.minusDays(1).toLocalDate();
      this.endAt = now.plusDays(10).toLocalDate();

      this.number = "TEST-PROJ-" + DETERMINISTIC_PROJECT_NUMBER_SEQ.getAndIncrement();

      this.roadEvent = RoadEventFixtures.deterministicRoadEventPutDto(clock).build();

      var dto = new ContractorPutDto();
      dto.setId(null);
      dto.setActive(true);
      dto.setName("Contractor-" + DETERMINISTIC_PROJECT_NUMBER_SEQ.getAndIncrement());
      dto.setAddr1("123 Main St");
      dto.setAddr2(null);
      dto.setCity("Cheyenne");
      dto.setState("WY");
      dto.setZip("82001");
      dto.setPhone("(###) ###-####");

      this.contractor = dto;
    }

    public DeterministicProjectPutDtoBuilder id(Long id) {
      this.id = id;
      return this;
    }

    public DeterministicProjectPutDtoBuilder name(String name) {
      this.name = name;
      return this;
    }

    public DeterministicProjectPutDtoBuilder description(String description) {
      this.description = description;
      return this;
    }

    public DeterministicProjectPutDtoBuilder status(ProjectStatusDto status) {
      this.status = status;
      return this;
    }

    public DeterministicProjectPutDtoBuilder notes(String notes) {
      this.notes = notes;
      return this;
    }

    public DeterministicProjectPutDtoBuilder hyperlink(URI hyperlink) {
      this.hyperlink = hyperlink;
      return this;
    }

    public DeterministicProjectPutDtoBuilder startAt(OffsetDateTime startAt) {
      this.startAt = startAt == null ? null : startAt.toLocalDate();
      return this;
    }

    public DeterministicProjectPutDtoBuilder endAt(OffsetDateTime endAt) {
      this.endAt = endAt == null ? null : endAt.toLocalDate();
      return this;
    }

    /** Deterministic and unique by default; override only when a test cares. */
    public DeterministicProjectPutDtoBuilder number(String number) {
      this.number = number;
      return this;
    }

    public DeterministicProjectPutDtoBuilder roadEvent(
        wyo.dot.conadmin.road_event.service.RoadEventPutDto roadEvent) {
      this.roadEvent = roadEvent;
      return this;
    }

    /** Keep explicit so tests choose when contacts matter. */
    public DeterministicProjectPutDtoBuilder noContacts() {
      this.contacts.clear();
      return this;
    }

    public DeterministicProjectPutDtoBuilder addContact(ProjectContactPutDto contact) {
      this.contacts.add(contact);
      return this;
    }

    public DeterministicProjectPutDtoBuilder contractor(ContractorPutDto contractor) {
      this.contractor = contractor;
      return this;
    }

    public DeterministicProjectPutDtoBuilder noContractor() {
      this.contractor = null;
      return this;
    }

    public ProjectPutDto build() {
      var dto = new ProjectPutDto();
      dto.setId(id);
      dto.setName(name);
      dto.setDescription(description);
      dto.setStatus(status);
      dto.setNotes(notes);
      dto.setHyperlink(hyperlink);

      dto.setStartAt(startAt);
      dto.setEndAt(endAt);

      dto.setNumber(number);

      dto.setContacts(new ArrayList<>(contacts));

      dto.setRoadEvent(roadEvent);

      dto.setContractor(contractor);

      return dto;
    }
  }
}
