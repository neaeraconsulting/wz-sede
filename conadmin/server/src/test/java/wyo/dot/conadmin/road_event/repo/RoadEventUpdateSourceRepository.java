package wyo.dot.conadmin.road_event.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoadEventUpdateSourceRepository
    extends JpaRepository<RoadEventUpdateSourceDbo, Long>,
        RevisionRepository<RoadEventUpdateSourceDbo, Long, Integer> {}
