package wyo.dot.conadmin.project.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.contractor.ContractorFeedGetDto;
import wyo.dot.conadmin.project_contacts.service.ProjectContactFeedGetDto;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventFeedGetDto;

@Data
@Schema(description = "Detailed project information for text-based construction event feeds")
public class ProjectFeedGetDto {
  @Schema(
      description = "The unique identifier for the project",
      example = "I25-CHEY-PLATTE",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private String projectNumber;

  @Schema(
      description = "Official name of the construction project",
      example = "I-25 Cheyenne to Wheatland Pavement",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private String projectName;

  @Schema(
      description = "A detailed description of the project and its objectives",
      example = "Project notes",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String description;

  @Schema(
      description = "The scheduled start date of the project (YYYYMMDD)",
      example = "20251205",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String startDate;

  @Schema(
      description = "The estimated completion date of the project (YYYYMMDD)",
      example = "20260227",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String completionDate;

  @Schema(
      description = "Contact information for the WYDOT representative responsible for this project")
  private ProjectContactFeedGetDto wydotContact;

  @Schema(description = "Contact information for the contractor responsible for the project")
  private ContractorFeedGetDto contractorContact;

  @Schema(
      description = "List of specific delays associated with this project",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private List<RoadSubEventFeedGetDto> delays;
}
