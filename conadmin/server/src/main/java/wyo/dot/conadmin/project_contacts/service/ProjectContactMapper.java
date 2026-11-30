package wyo.dot.conadmin.project_contacts.service;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;

@Mapper(componentModel = "spring")
public interface ProjectContactMapper {

  ProjectContactGetDto toDto(ProjectContactDbo dbo);

  @Mapping(target = "phone", source = "contact.phone")
  @Mapping(target = "lastName", source = "contact.lastName")
  @Mapping(target = "firstName", source = "contact.firstName")
  @Mapping(target = "email", source = "contact.email")
  ProjectContactFeedGetDto toFeedDto(ProjectContactDbo dbo);

  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "project", ignore = true)
  ProjectContactDbo createDtoToDbo(ProjectContactCreateDto dto);

  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "project", ignore = true)
  ProjectContactDbo updateDtoToDbo(ProjectContactUpdateDto dto);

  ProjectContactCreateDto putToCreate(ProjectContactPutDto dto);

  ProjectContactUpdateDto putToUpdate(ProjectContactPutDto dto);

  List<ProjectContactGetDto> toDto(List<ProjectContactDbo> projectContactDbo);

  /**
   * Gets the contact information from the associated project. Returns null if not available or no project.
   */
  @Named("getContactFromSubEventDbo")
  public default ProjectContactFeedGetDto getContactFromSubEventDbo(RoadSubEventDbo roadSubEvent) {
    if (roadSubEvent == null
        || roadSubEvent.getRoadEvent() == null
        || roadSubEvent.getRoadEvent().getProject() == null) {
      return null;
    }
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project.getContacts() == null || project.getContacts().isEmpty()) {
      return null;
    }
    // return only the Resident Engineer contact if available
    ProjectContactDbo residentEngineer =
        project.getContacts().stream()
            .filter(contact -> contact.getContactType().getCode().equals("R"))
            .findFirst()
            .orElse(null);
    if (residentEngineer == null) {
      return null;
    }
    return toFeedDto(residentEngineer);
  }
}
