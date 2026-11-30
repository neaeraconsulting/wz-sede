package wyo.dot.conadmin.road_event.service;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import wyo.dot.conadmin.road_event.repo.RoadEventWorkTypeDbo;

@Mapper
public interface WorkTypeMapper {

  @Mapping(source = "code", target = "roadEventWorkTypeId.code")
  RoadEventWorkTypeDbo toDbo(WorkTypeDto workTypeDto);

  @Mapping(source = "roadEventWorkTypeId.code", target = "code")
  WorkTypeDto toDto(RoadEventWorkTypeDbo roadEventWorkTypeDbo);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(source = "code", target = "roadEventWorkTypeId.code")
  RoadEventWorkTypeDbo partialUpdate(
      WorkTypeDto workTypeDto, @MappingTarget RoadEventWorkTypeDbo roadEventWorkTypeDbo);
}
