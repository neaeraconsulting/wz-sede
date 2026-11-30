package wyo.dot.conadmin.contact.service;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import wyo.dot.conadmin.contact.repo.ContactChoiceDbo;

@Mapper(componentModel = "spring")
public interface ContactMapper {
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "projectContacts", ignore = true)
  // TODO: Ensure 'active' status is correctly set during update operations
  // Set to true in the meantime
  @Mapping(target = "active", constant = "true")
  ContactChoiceDbo toDbo(ContactUpdateDto contact);

  @Mapping(target = "projectContacts", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(
      target = "active",
      constant = "true") // since we're creating it we can assume it should be active
  @Mapping(target = "createdAt", ignore = true) // should be system defined
  @Mapping(target = "updatedAt", ignore = true) // should be system defined
  ContactChoiceDbo toDbo(ContactCreateDto contact);

  ContactGetDto toDto(ContactChoiceDbo contact);
}
