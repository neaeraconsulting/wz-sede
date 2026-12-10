package wyo.dot.conadmin.road_event.pending.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface PendingRoadEventRepository
    extends JpaRepository<PendingRoadEvent, Long>,
        RevisionRepository<PendingRoadEvent, Long, Integer> {
  PendingRoadEvent findPendingRoadEventByRequestId(Long requestId);

  long countByExternalId(Long externalId);
}
