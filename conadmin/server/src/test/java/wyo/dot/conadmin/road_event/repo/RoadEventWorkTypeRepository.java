package wyo.dot.conadmin.road_event.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface RoadEventWorkTypeRepository
    extends JpaRepository<RoadEventWorkTypeDbo, RoadEventWorkTypeId>,
        RevisionRepository<RoadEventWorkTypeDbo, RoadEventWorkTypeId, Integer> {}
