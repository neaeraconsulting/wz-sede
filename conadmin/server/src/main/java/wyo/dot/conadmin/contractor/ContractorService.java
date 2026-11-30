package wyo.dot.conadmin.contractor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ContractorService {
  ContractorChoiceDbo getContractorChoiceById(Integer id);

  Page<ContractorChoiceDbo> getAllActiveContractorChoices(Pageable page);

  Page<ContractorChoiceDbo> searchActiveContractors(String name, Pageable pageable);

  ContractorChoiceDbo add(ContractorCreateDto contractorCreateDto);

  ContractorChoiceDbo update(ContractorUpdateDto contractorUpdateDto);

  ContractorChoiceDbo addOrUpdate(ContractorPutDto contractorPutDto);
}
