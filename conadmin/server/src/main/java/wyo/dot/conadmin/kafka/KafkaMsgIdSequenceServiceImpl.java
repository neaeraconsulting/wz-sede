package wyo.dot.conadmin.kafka;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

@Service
public class KafkaMsgIdSequenceServiceImpl implements KafkaMsgIdSequenceService {
  @PersistenceContext private EntityManager em;

  @Override
  public Long getNextSequenceId() {
    return (Long)
        em.createNativeQuery("SELECT nextval('conadmin.kafka_msg_id_seq')").getSingleResult();
  }
}
