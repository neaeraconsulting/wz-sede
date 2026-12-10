package wyo.dot.conadmin.road_event.pending.repo;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventDecisionDto;

public interface PendingRoadEventHistoryRepository
    extends JpaRepository<PendingRoadEventHistory, Long>,
        RevisionRepository<PendingRoadEventHistory, Long, Integer> {
  List<PendingRoadEventHistory> findAllByPendingRoadEventId(Long pendingRoadEventId);

  /**
   * Returns decisions in the half-open {@code [start, end)} range. External ID comes from the live
   * pending row when available and otherwise from its Envers deletion revision.
   *
   * <p>TODO: Store and backfill external ID on the history row, then remove the audit-table join.
   */
  @Query(
      value =
          """
          SELECT NEW wyo.dot.conadmin.road_event.pending.service.PendingRoadEventDecisionDto(
            h.id,
            h.pendingRoadEventId,
            h.relatedRoadEventId,
            h.action,
            h.actionTimestamp,
            COALESCE(p.externalId, pa.externalId)
          )
          FROM PendingRoadEventHistory h
          LEFT JOIN PendingRoadEvent p
            ON p.id = h.pendingRoadEventId
          LEFT JOIN PendingRoadEventAudit pa
            ON pa.id.pendingRoadEventId = h.pendingRoadEventId
           AND pa.revisionType = 2
          WHERE h.actionTimestamp >= :start
            AND h.actionTimestamp < :end
          ORDER BY h.actionTimestamp DESC, h.id DESC
          """,
      countQuery =
          """
          SELECT count(h) FROM PendingRoadEventHistory h
          WHERE h.actionTimestamp >= :start
            AND h.actionTimestamp < :end
          """)
  Page<PendingRoadEventDecisionDto> findDecisions(
      @Param("start") Instant start, @Param("end") Instant end, Pageable pageable);
}
