package wyo.dot.conadmin.contact;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.contact.service.ContactGetDto;
import wyo.dot.conadmin.contact.service.ContactMapper;
import wyo.dot.conadmin.contact.service.ContactService;
import wyo.dot.conadmin.contact_type.ContactTypeDto;
import wyo.dot.conadmin.contact_type.ContactTypeService;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {
  private final ContactMapper contactMapper;
  private final ContactService contactService;
  private final ContactTypeService contactTypeService;

  @GetMapping
  @Operation(
      summary = "List all contact choices with optional search",
      operationId = "listContacts",
      description =
          "List all contact choices with optional search by email, firstName, or lastName")
  public Page<ContactGetDto> list(
      @PageableDefault(page = 0, size = 20) Pageable pageable,
      @RequestParam(required = false) String term) {
    return contactService.searchActiveContactChoices(term, pageable).map(contactMapper::toDto);
  }

  @GetMapping("/{id}")
  @Operation(
      summary = "Get contact choice by id",
      operationId = "getContactById",
      description = "Get contact choice by id")
  public ContactGetDto getContactById(@PositiveOrZero @PathVariable Integer id) {
    return contactMapper.toDto(contactService.getContactChoiceById(id));
  }

  // Contact Types
  @GetMapping("/types")
  @Operation(
      summary = "List all contact types",
      operationId = "listContactTypes",
      description = "List all available contact types")
  public List<ContactTypeDto> listContactTypes() {
    return contactTypeService.getAllContactTypes();
  }
}
