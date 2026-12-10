package wyo.dot.conadmin.project_contacts.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectContactRepository extends JpaRepository<ProjectContactDbo, Long> {

  List<ProjectContactDbo> findByProject_KeyOrderByContactType_IdAscContact_IdAsc(Long projectId);

  List<ProjectContactDbo> findByProject_KeyAndContactType_Code(
      Long projectKey, String contactTypeCode);
}
