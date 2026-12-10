package wyo.dot.conadmin.mappers;

import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ValueMapping;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.protobuf.conadmin.ProjectCreated;
import wyo.dot.protobuf.conadmin.ProjectUpdated;

@Mapper(
    collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    uses = {TimestampMapper.class})
public interface ProjectProtoMapper {

  @Mapping(target = "id", source = "key")
  @Mapping(target = "endDate", source = "completionDate")
  @Mapping(target = "creationDate", source = "createdAt")
  @Mapping(target = "activeStatus", source = "status")
  wyo.dot.protobuf.Project projectDboToProjectProto(ProjectDbo project);

  @Mapping(target = "project", source = "project")
  ProjectCreated projectDboToProjectCreated(ProjectDbo project);

  @Mapping(target = "project", source = "project")
  ProjectUpdated projectDboToProjectUpdatedProto(ProjectDbo project);

  @ValueMapping(source = "A", target = "PROJECT_ACTIVE_STATUS_ACTIVE")
  @ValueMapping(source = "S", target = "PROJECT_ACTIVE_STATUS_SUSPENDED")
  @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.THROW_EXCEPTION)
  wyo.dot.protobuf.Project.ProjectActiveStatus projectStatusStringToProjectActiveStatusProto(
      String status);
}
