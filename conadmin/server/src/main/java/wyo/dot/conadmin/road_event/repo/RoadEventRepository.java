package wyo.dot.conadmin.road_event.repo;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface RoadEventRepository
    extends JpaRepository<RoadEventDbo, Long>, RevisionRepository<RoadEventDbo, Long, Integer> {

  @Query(
      """
    SELECT r
    FROM RoadEventDbo r
    LEFT JOIN FETCH r.fieldDevices
    WHERE r.id = :id
    """)
  Optional<RoadEventDbo> findByIdWithFieldDevices(Long id);

  Optional<RoadEventDbo> findByExternalId(Long externalId);

  @Query(
      value =
          """
      SELECT DISTINCT r FROM RoadEventDbo r
      WHERE (:includeResultsWithProjectAssignments = true OR r.project IS NULL)
      AND (:search IS NULL OR :search = ''
           OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))
      AND (:hasStatusFilter = false OR r.status IN :statuses)
      AND (:hasWorkZoneTypeFilter = false OR r.workZoneType IN :workZoneTypes)
      """,
      countQuery =
          """
      SELECT COUNT(DISTINCT r.id) FROM RoadEventDbo r
      WHERE (:includeResultsWithProjectAssignments = true OR r.project IS NULL)
      AND (:search IS NULL OR :search = ''
           OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))
      AND (:hasStatusFilter = false OR r.status IN :statuses)
      AND (:hasWorkZoneTypeFilter = false OR r.workZoneType IN :workZoneTypes)
      """)
  @Nonnull
  Page<RoadEventDbo> findAllWithFilters(
      boolean includeResultsWithProjectAssignments,
      String search,
      List<RoadEventStatus> statuses,
      List<WorkZoneType> workZoneTypes,
      boolean hasStatusFilter,
      boolean hasWorkZoneTypeFilter,
      @Nonnull Pageable pageable);

  boolean existsByExternalId(Long externalId);

  @EntityGraph(
      attributePaths = {
        "workTypes",
        "roadSubEvents.eventRecurrence",
        "roadSubEvents.baseLayer.lanes",
        "roadSubEvents.speedReductionLayer",
        "roadSubEvents.workerPresenceLayer",
        "fieldDevices.fieldDevice"
      })
  @Query(
      """
      SELECT re FROM RoadEventDbo re
      WHERE (re.createdAt >= :start AND re.createdAt <= :end)
         OR (re.lastUpdatedAt >= :start AND re.lastUpdatedAt <= :end)
      """)
  List<RoadEventDbo> findRoadEventsChangedBetween(Instant start, Instant end);
}
