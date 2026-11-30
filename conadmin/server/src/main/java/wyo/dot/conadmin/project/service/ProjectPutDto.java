package wyo.dot.conadmin.project.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.contractor.ContractorPutDto;
import wyo.dot.conadmin.project_contacts.service.ProjectContactPutDto;
import wyo.dot.conadmin.road_event.service.RoadEventPutDto;

@Data
@Schema(description = "Project definition for creating or updating projects and it's resources")
public class ProjectPutDto {

  @Schema(description = "Unique identifier for the resource", example = "1")
  private Long id;

  @Schema(description = "The name of the project", example = "Pot Hole Fill on I-80")
  @NotNull @Size(max = 100) private String name;

  @Schema(description = "The project number assigned by WYDOT", example = "STP-N561041CARSTA5")
  @NotNull @Size(max = 50) private String number;

  @Schema(description = "The current status of the project", example = "ACTIVE")
  @NotNull private ProjectStatusDto status;

  @Schema(description = "Project description", example = "This project is to fill potholes on I-25")
  @Size(max = 1000) private String description;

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

  @Schema(description = "WYDOT district identifiers associated with the project")
  @NotNull @Valid private List<Integer> districtIds = new ArrayList<>();

  @Schema(
      description =
          "Array of contacts (new and existing) to be associated with the project. Excluded contacts will be removed")
  @Valid private List<@Valid ProjectContactPutDto> contacts;

  @Schema(
      description =
          "Contractor to be associated with the project. Can create new or update existing")
  @Valid private ContractorPutDto contractor;

  @Schema(description = "The road event associated with the project")
  @NotNull @Valid private RoadEventPutDto roadEvent;
}
