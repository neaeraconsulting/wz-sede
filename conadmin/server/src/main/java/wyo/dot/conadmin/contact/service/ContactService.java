package wyo.dot.conadmin.contact.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import wyo.dot.conadmin.contact.repo.ContactChoiceDbo;

public interface ContactService {
  ContactChoiceDbo getContactChoiceById(Integer id);

  Page<ContactChoiceDbo> searchActiveContactChoices(String term, Pageable pageable);

  ContactChoiceDbo createContactChoice(ContactCreateDto contactChoice);

  ContactChoiceDbo updateContactChoice(ContactUpdateDto contactChoice);

  ContactChoiceDbo updateContactChoice(ContactChoiceDbo contactChoice);

  ContactChoiceDbo createContactChoice(@NotNull ContactChoiceDbo contact);
}
