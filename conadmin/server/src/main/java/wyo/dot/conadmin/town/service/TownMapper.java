package wyo.dot.conadmin.town.service;

import java.util.List;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import wyo.dot.conadmin.town.repo.TownDbo;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TownMapper {
  TownGetDto toDto(TownDbo townDbo);

  @Mapping(target = "id", source = "townId")
  @Mapping(target = "name", ignore = true)
  TownDbo toDbo(Long townId);

  Set<TownDbo> toDboSet(List<Long> list);
}
