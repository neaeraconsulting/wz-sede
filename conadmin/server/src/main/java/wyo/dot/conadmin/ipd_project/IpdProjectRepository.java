package wyo.dot.conadmin.ipd_project;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IpdProjectRepository extends JpaRepository<IpdProjectDbo, Integer> {
  Page<IpdProjectDbo> findByProjectNameContainingIgnoreCase(String name, Pageable pageable);
}
