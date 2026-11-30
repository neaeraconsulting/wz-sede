package wyo.dot.conadmin.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

@Service
public class SequenceService {

  @PersistenceContext private EntityManager em;

  /**
   * Return the next value from a sequence, e.g. "conadmin.road_event_external_id_seq".
   */
  public long nextLong(String sequenceName) {
    Object val =
        em.createNativeQuery("SELECT nextval(:seq)")
            .setParameter("seq", sequenceName)
            .setFlushMode(FlushModeType.COMMIT)
            .getSingleResult();

    return Long.parseLong(val.toString());
  }
}
