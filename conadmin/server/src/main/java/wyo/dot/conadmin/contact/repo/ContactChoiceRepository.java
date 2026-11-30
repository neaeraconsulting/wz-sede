package wyo.dot.conadmin.contact.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactChoiceRepository extends JpaRepository<ContactChoiceDbo, Integer> {
  @Query(
      """
  select c
  from ContactChoiceDbo c
  where c.active = true and (
    :term is null
    or lower(c.email)     like concat('%', lower(cast(:term as string)), '%')
    or lower(c.firstName) like concat('%', lower(cast(:term as string)), '%')
    or lower(c.lastName)  like concat('%', lower(cast(:term as string)), '%')
  )
""")
  Page<ContactChoiceDbo> search(@Param("term") String term, Pageable pageable);
}
