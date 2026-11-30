package wyo.dot.conadmin.contact_type;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContactTypeServiceImpl implements ContactTypeService {

  private final ContactTypeRepository contactTypeRepository;
  private final ContactTypeMapper contactTypeMapper;

  @Override
  public List<ContactTypeDto> getAllContactTypes() {
    return contactTypeRepository.findAll().stream().map(contactTypeMapper::dboToDto).toList();
  }
}
