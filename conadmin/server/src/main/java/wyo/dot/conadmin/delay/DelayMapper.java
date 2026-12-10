package wyo.dot.conadmin.delay;

import java.math.BigDecimal;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2;

@Mapper
public interface DelayMapper {

  @Mapping(source = "id", target = "code")
  DelayGetDto toDto(DelayChoicesV2 delay);

  List<DelayGetDto> toDtos(List<DelayChoicesV2> delays);

  @Mapping(target = "id", source = "code")
  DelayChoicesV2 toDbo(BigDecimal code);

  default BigDecimal toCode(DelayGetDto dto) {
    if (dto == null) {
      return null;
    }
    return dto.getCode();
  }
}
