package wyo.dot.conadmin.mappers;

import static org.junit.jupiter.api.Assertions.*;

import com.google.protobuf.util.Timestamps;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wyo.dot.conadmin.util.ProjectFixtures;
import wyo.dot.protobuf.conadmin.ProjectCreated;
import wyo.dot.protobuf.conadmin.ProjectUpdated;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {TimestampMapperImpl.class, ProjectProtoMapperImpl.class})
class ProjectProtoMapperTest {

  final Faker faker = new Faker();

  @Autowired private ProjectProtoMapper projectProtoMapper;

  @Test
  void projectDboToProjectProto() {

    var completionDate =
        faker
            .timeAndDate()
            .future()
            .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
            .atOffset(ZoneOffset.UTC);

    var startDate =
        faker
            .timeAndDate()
            .future()
            .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
            .atOffset(ZoneOffset.UTC);
    var project = ProjectFixtures.getProjectDbo(startDate, completionDate);

    wyo.dot.protobuf.Project expectedProto =
        wyo.dot.protobuf.Project.newBuilder()
            .setId(project.getKey())
            .setName(project.getName())
            .setDescription(project.getDescription())
            .setActiveStatus(
                projectProtoMapper.projectStatusStringToProjectActiveStatusProto(
                    project.getStatus()))
            .setCreationDate(Timestamps.fromMillis(project.getCreatedAt().toEpochMilli()))
            .setStartDate(Timestamps.fromMillis(startDate.toInstant().toEpochMilli()))
            .setEndDate(Timestamps.fromMillis(completionDate.toInstant().toEpochMilli()))
            .build();

    var resultProto = projectProtoMapper.projectDboToProjectProto(project);
    assertEquals(expectedProto, resultProto);
    assertEquals(
        project.getCreatedAt().truncatedTo(ChronoUnit.SECONDS),
        Instant.ofEpochSecond(resultProto.getCreationDate().getSeconds()));
  }

  @Test
  void projectDboToProjectCreatedProto() {
    var startDate =
        faker
            .timeAndDate()
            .future()
            .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
            .atOffset(ZoneOffset.UTC);
    var completionDate =
        faker
            .timeAndDate()
            .future()
            .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
            .atOffset(ZoneOffset.UTC);
    var project = ProjectFixtures.getProjectDbo(startDate, completionDate);

    wyo.dot.protobuf.Project internalProjectProto =
        wyo.dot.protobuf.Project.newBuilder()
            .setId(project.getKey())
            .setName(project.getName())
            .setDescription(project.getDescription())
            .setActiveStatus(
                projectProtoMapper.projectStatusStringToProjectActiveStatusProto(
                    project.getStatus()))
            .setCreationDate(Timestamps.fromMillis(project.getCreatedAt().toEpochMilli()))
            .setStartDate(Timestamps.fromMillis(startDate.toInstant().toEpochMilli()))
            .setEndDate(Timestamps.fromMillis(completionDate.toInstant().toEpochMilli()))
            .build();

    ProjectCreated expectedProto =
        ProjectCreated.newBuilder().setProject(internalProjectProto).build();

    ProjectCreated actualProto = projectProtoMapper.projectDboToProjectCreated(project);
    assertEquals(expectedProto, actualProto);
    assertEquals(
        project.getCreatedAt().truncatedTo(ChronoUnit.SECONDS),
        Instant.ofEpochSecond(actualProto.getProject().getCreationDate().getSeconds()));
  }

  @Test
  void projectDboToProjectUpdatedProto() {
    var startDate =
        faker
            .timeAndDate()
            .future()
            .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
            .atOffset(ZoneOffset.UTC);
    var completionDate =
        faker
            .timeAndDate()
            .future()
            .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
            .atOffset(ZoneOffset.UTC);
    var project = ProjectFixtures.getProjectDbo(startDate, completionDate);

    wyo.dot.protobuf.Project internalProjectProto =
        wyo.dot.protobuf.Project.newBuilder()
            .setId(project.getKey())
            .setName(project.getName())
            .setDescription(project.getDescription())
            .setActiveStatus(
                projectProtoMapper.projectStatusStringToProjectActiveStatusProto(
                    project.getStatus()))
            .setCreationDate(Timestamps.fromMillis(project.getCreatedAt().toEpochMilli()))
            .setStartDate(Timestamps.fromMillis(startDate.toInstant().toEpochMilli()))
            .setEndDate(Timestamps.fromMillis(completionDate.toInstant().toEpochMilli()))
            .build();
    ProjectUpdated expectedProto =
        ProjectUpdated.newBuilder().setProject(internalProjectProto).build();

    var resultProto = projectProtoMapper.projectDboToProjectUpdatedProto(project);
    assertEquals(expectedProto, resultProto);
    assertEquals(
        project.getCreatedAt().truncatedTo(ChronoUnit.SECONDS),
        Instant.ofEpochSecond(resultProto.getProject().getCreationDate().getSeconds()));
  }

  @Test
  void projectStatusStringToProjectActiveStatusProto() {
    // Test for status "A"
    var resultActive = projectProtoMapper.projectStatusStringToProjectActiveStatusProto("A");
    assertEquals(
        wyo.dot.protobuf.Project.ProjectActiveStatus.PROJECT_ACTIVE_STATUS_ACTIVE, resultActive);

    // Test for status "S"
    var resultSuspended = projectProtoMapper.projectStatusStringToProjectActiveStatusProto("S");
    assertEquals(
        wyo.dot.protobuf.Project.ProjectActiveStatus.PROJECT_ACTIVE_STATUS_SUSPENDED,
        resultSuspended);

    // Test for invalid status
    assertThrows(
        IllegalArgumentException.class,
        () -> projectProtoMapper.projectStatusStringToProjectActiveStatusProto("INVALID"));
  }
}
