package wyo.dot.conadmin.project.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.net.URI;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.contractor.ContractorGetDto;
import wyo.dot.conadmin.field_device.FieldDeviceDto;
import wyo.dot.conadmin.project_contacts.service.ProjectContactGetDto;
import wyo.dot.conadmin.road_event.service.RoadEventGetDto;

@Data
@Schema(name = "ProjectGetDto", description = "Project details returned by the API")
public class ProjectGetDto {

  @Schema(
      description = "Unique identifier for the resource",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Long id;

  @Schema(
      description = "The name of the project",
      example = "Pot Hole Fill on I-80",
      maxLength = 100)
  private String name;

  @Schema(
      description = "The project number assigned by WYDOT",
      example = "STP-N561041CARSTA5",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String number;

  @Schema(
      description = "The current status of the project",
      example = "ACTIVE",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private ProjectStatusDto status;

  @Schema(
      description = "Project description",
      example = "This project is to fill potholes on I-25",
      maxLength = 1000)
  private String description;

  @Schema(
      description = "Additional notes for the project",
      example = "This project is funded by the state")
  private String notes;

  @Schema(
      description = "Reference link for more information",
      example = "https://example.com/project1",
      maxLength = 300)
  private URI hyperlink;

  @Schema(description = "A standardized date representation", example = "2021-12-31")
  private LocalDate startAt;

  @Schema(description = "A standardized date representation", example = "2021-12-31")
  private LocalDate endAt;

  @Schema(
      description = "A standardized datetime representation created and managed server-side",
      example = "2021-12-31T23:59:59Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private OffsetDateTime createdAt;

  @Schema(
      description = "A standardized datetime representation created and managed server-side",
      example = "2021-12-31T23:59:59Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private OffsetDateTime updatedAt;

  @Schema(description = "Devices associated with the project")
  private List<FieldDeviceDto> devices;

  @Schema(
      description = "WYDOT district identifiers associated with the project",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private List<Integer> districts;

  @Schema(description = "Contacts related to the project")
  private List<ProjectContactGetDto> contacts;

  @Schema(description = "Contractor associated with the project")
  private ContractorGetDto contractor;

  @Schema(
      description = "The road event associated with the project",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private RoadEventGetDto roadEvent;
}
