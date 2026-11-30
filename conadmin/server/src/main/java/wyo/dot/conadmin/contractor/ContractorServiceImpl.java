package wyo.dot.conadmin.contractor;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.mappers.ContractorMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class ContractorServiceImpl implements ContractorService {
  private final ContractorMapper contractorMapper;
  private final ContractorRepository contractorRepository;

  @Override
  public ContractorChoiceDbo getContractorChoiceById(Integer id) {
    return contractorRepository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Contractor not found for id " + id));
  }

  @Override
  public Page<ContractorChoiceDbo> getAllActiveContractorChoices(Pageable page) {
    return contractorRepository.findAllByActiveTrue(page);
  }

  @Override
  public Page<ContractorChoiceDbo> searchActiveContractors(String name, Pageable pageable) {
    if (name == null || name.trim().isEmpty()) {
      return contractorRepository.findAllByActiveTrue(pageable);
    }
    return contractorRepository.findByNameContainingIgnoreCaseAndActiveTrue(name.trim(), pageable);
  }

  @Override
  public ContractorChoiceDbo add(ContractorCreateDto contractorChoiceDbo) {
    var choiceDbo = contractorMapper.createDtoToEntity(contractorChoiceDbo);
    return contractorRepository.save(choiceDbo);
  }

  @Override
  public ContractorChoiceDbo update(ContractorUpdateDto contractorChoiceDto) {
    contractorRepository
        .findById(contractorChoiceDto.getId())
        .orElseThrow(
            () ->
                new EntityNotFoundException(
                    "Contractor not found with id:" + contractorChoiceDto.getId()));
    var updateDbo = contractorMapper.updateDtoToEntity(contractorChoiceDto);
    return contractorRepository.save(updateDbo);
  }

  @Override
  public ContractorChoiceDbo addOrUpdate(ContractorPutDto dto) {
    if (dto.getId() == null) {
      var create = contractorMapper.putToCreate(dto);
      return add(create);
    } else {
      var update = contractorMapper.putToUpdate(dto);
      return update(update);
    }
  }
}
