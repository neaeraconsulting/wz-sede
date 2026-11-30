package wyo.dot.conadmin.road_sub_event.repo;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoadSubEventRepository
    extends JpaRepository<RoadSubEventDbo, Long>,
        RevisionRepository<RoadSubEventDbo, Long, Integer> {

  @EntityGraph(
      attributePaths = {
        "roadEvent.project.contractor",
        "roadEvent.project.contacts.contact",
        "roadEvent.project.contacts.contactType",
        "roadEvent.roadEventRecurrence",
        "roadEvent.workTypes",
        "eventRecurrence",
        "baseLayer.lanes",
        "speedReductionLayer",
        "workerPresenceLayer",
        "commonRouteNames",
        "delayCode",
      })
  List<RoadSubEventDbo> findAllByDisabledIsFalse();

  @EntityGraph(
      attributePaths = {
        "roadEvent.project.contractor",
        "roadEvent.project.contacts.contact",
        "roadEvent.project.contacts.contactType",
        "roadEvent.roadEventRecurrence",
        "roadEvent.workTypes",
        "roadEvent.towns",
        "eventRecurrence",
        "baseLayer.lanes",
        "speedReductionLayer",
        "workerPresenceLayer",
        "delayCode",
        "commonRouteNames",
      })
  @Query(
      "SELECT rse FROM RoadSubEventDbo rse WHERE rse.disabled = false "
          + "AND (:town IS NULL OR :town = '' OR EXISTS (SELECT t FROM rse.roadEvent.towns t WHERE LOWER(t.name) = LOWER(:town))) "
          + "AND (:route IS NULL OR :route = '' OR EXISTS (SELECT rn FROM rse.commonRouteNames rn WHERE LOWER(rn.id.commonName) = LOWER(:route)))")
  List<RoadSubEventDbo> findAllByDisabledIsFalseAndInTownAndOnRoute(String town, String route);
}
