package wyo.dot.conadmin.contact.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.contact.repo.ContactChoiceDbo;
import wyo.dot.conadmin.contact.repo.ContactChoiceRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ContactServiceImpl implements ContactService {
  private final ContactChoiceRepository contactChoiceRepository;
  private final ContactMapper contactMapper;

  @Override
  public ContactChoiceDbo getContactChoiceById(Integer id) {
    return contactChoiceRepository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Contact choice not found with id: " + id));
  }

  @Override
  public Page<ContactChoiceDbo> searchActiveContactChoices(String term, Pageable pageable) {
    return contactChoiceRepository.search(term, pageable);
  }

  @Override
  public ContactChoiceDbo createContactChoice(ContactCreateDto contactChoice) {
    var newContactChoice = contactMapper.toDbo(contactChoice);
    return contactChoiceRepository.save(newContactChoice);
  }

  @Override
  public ContactChoiceDbo updateContactChoice(ContactUpdateDto contactChoice) {
    var update = contactMapper.toDbo(contactChoice);
    return contactChoiceRepository.save(update);
  }

  @Override
  public ContactChoiceDbo updateContactChoice(ContactChoiceDbo contactChoice) {
    return contactChoiceRepository.save(contactChoice);
  }

  @Override
  public ContactChoiceDbo createContactChoice(ContactChoiceDbo contact) {
    return contactChoiceRepository.save(contact);
  }
}
