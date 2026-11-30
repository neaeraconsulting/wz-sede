package wyo.dot.conadmin.contact_type;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContactTypeMapper {
  ContactTypeDto dboToDto(ContactTypeDbo contactType);

  @Mapping(target = "code", ignore = true)
  ContactTypeDbo dtoToDbo(ContactTypeDto contactTypeDto);
}
