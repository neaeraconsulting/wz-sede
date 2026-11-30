package wyo.dot.conadmin.contractor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContractorRepository extends JpaRepository<ContractorChoiceDbo, Integer> {
  Page<ContractorChoiceDbo> findAllByActiveTrue(Pageable pageable);

  Page<ContractorChoiceDbo> findByNameContainingIgnoreCaseAndActiveTrue(
      String name, Pageable pageable);
}
