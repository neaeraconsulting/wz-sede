package wyo.dot.conadmin.town.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TownRepository
    extends JpaRepositoryImplementation<TownDbo, Long>, RevisionRepository<TownDbo, Long, Integer> {

  @Query(
      """
  select t
  from TownDbo t
  where (:term is null
      or lower(t.name) like concat('%', lower(cast(:term as string)), '%'))
""")
  Page<TownDbo> search(@Param("term") String term, Pageable pageable);
}
