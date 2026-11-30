package wyo.dot.conadmin.mappers;

import jakarta.validation.Valid;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import wyo.dot.conadmin.contractor.ContractorChoiceDbo;
import wyo.dot.conadmin.contractor.ContractorCreateDto;
import wyo.dot.conadmin.contractor.ContractorFeedGetDto;
import wyo.dot.conadmin.contractor.ContractorGetDto;
import wyo.dot.conadmin.contractor.ContractorPutDto;
import wyo.dot.conadmin.contractor.ContractorUpdateDto;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;

@Mapper
public interface ContractorMapper {
  ContractorGetDto entityToGetDto(ContractorChoiceDbo contractor);

  ContractorFeedGetDto entityToFeedDto(ContractorChoiceDbo contractor);

  @Mapping(
      target = "active",
      constant = "true") // since we're creating the contractor, it's assumed we want it active
  @Mapping(target = "id", ignore = true)
  ContractorChoiceDbo createDtoToEntity(ContractorCreateDto contractor);

  ContractorChoiceDbo updateDtoToEntity(@Valid ContractorUpdateDto contractorUpdateDto);

  ContractorCreateDto putToCreate(ContractorPutDto src);

  ContractorUpdateDto putToUpdate(ContractorPutDto src);

  /**
   * Gets the contractor information from the associated project. Returns null if not available or no project.
   */
  @Named("getContractorFromSubEventDbo")
  default ContractorFeedGetDto getContractorFromSubEventDbo(RoadSubEventDbo roadSubEvent) {
    if (roadSubEvent == null
        || roadSubEvent.getRoadEvent() == null
        || roadSubEvent.getRoadEvent().getProject() == null) {
      return null;
    }
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project.getContractor() != null) {
      return entityToFeedDto(project.getContractor());
    }
    return null;
  }
}
