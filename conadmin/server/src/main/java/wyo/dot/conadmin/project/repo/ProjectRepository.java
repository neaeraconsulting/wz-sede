package wyo.dot.conadmin.project.repo;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

@Repository
public interface ProjectRepository
    extends JpaRepositoryImplementation<ProjectDbo, Long>,
        RevisionRepository<ProjectDbo, Long, Integer> {
  @Nonnull
  Page<ProjectDbo> findAll(@Nonnull Pageable pageable);

  @Nonnull
  Optional<ProjectDbo> findById(@Nonnull Long id);

  @Nonnull
  List<ProjectDbo> findByStartDate(@Nonnull String startDate);

  @Nonnull
  List<ProjectDbo> findByCompletionDate(@Nonnull String completionDate);

  @Query(
      """
      SELECT p FROM ProjectDbo p
      WHERE (p.createdAt >= :start AND p.createdAt <= :end)
         OR (p.lastUpdated >= :start AND p.lastUpdated <= :end)
      """)
  List<ProjectDbo> findProjectsChangedBetween(Instant start, Instant end);

  /**
   * Find projects with flexible filtering based on provided parameters.
   *
   * @param withoutRoadEvent  if true, filters to projects where roadEvent IS NULL
   * @param searchName        if not empty, filters to projects whose name contains this string (case-insensitive)
   * @param districtId1       if true, includes projects with district 1
   * @param districtId2       if true, includes projects with district 2
   * @param districtId3       if true, includes projects with district 3
   * @param districtId4       if true, includes projects with district 4
   * @param districtId5       if true, includes projects with district 5
   * @param statuses          list of statuses to filter by, if hasStatusFilter is true
   * @param hasDistrictFilter if false, district filter is not applied
   * @param hasSearchFilter   if false, search filter is not applied
   * @param hasStatusFilter   if false, status filter is not applied
   * @param pageable          pagination information
   * @return Page of ProjectDbo matching all active filters
   */
  @Query(
      value =
          """
      SELECT DISTINCT p FROM ProjectDbo p
      LEFT JOIN p.roadEvent re
      WHERE (:withoutRoadEvent = false OR p.roadEvent IS NULL)
      AND (:hasSearchFilter = false OR LOWER(p.name) LIKE LOWER(CONCAT('%', :searchName, '%')))
      AND (:hasDistrictFilter = false OR
           (:districtId1 = true AND p.districts LIKE '%1%') OR
           (:districtId2 = true AND p.districts LIKE '%2%') OR
           (:districtId3 = true AND p.districts LIKE '%3%') OR
           (:districtId4 = true AND p.districts LIKE '%4%') OR
           (:districtId5 = true AND p.districts LIKE '%5%'))
      AND (:hasStatusFilter = false OR p.status IN :statuses)
      AND (:hasWorkZoneTypeFilter = false OR (re IS NOT NULL AND re.workZoneType IN :workZoneTypes))
      """,
      countQuery =
          """
      SELECT COUNT(DISTINCT p.key) FROM ProjectDbo p
      LEFT JOIN p.roadEvent re
      WHERE (:withoutRoadEvent = false OR p.roadEvent IS NULL)
      AND (:hasSearchFilter = false OR LOWER(p.name) LIKE LOWER(CONCAT('%', :searchName, '%')))
      AND (:hasDistrictFilter = false OR
           (:districtId1 = true AND p.districts LIKE '%1%') OR
           (:districtId2 = true AND p.districts LIKE '%2%') OR
           (:districtId3 = true AND p.districts LIKE '%3%') OR
           (:districtId4 = true AND p.districts LIKE '%4%') OR
           (:districtId5 = true AND p.districts LIKE '%5%'))
      AND (:hasStatusFilter = false OR p.status IN :statuses)
      AND (:hasWorkZoneTypeFilter = false OR (re IS NOT NULL AND re.workZoneType IN :workZoneTypes))
      """)
  @Nonnull
  Page<ProjectDbo> findProjectsWithFilters(
      boolean withoutRoadEvent,
      String searchName,
      boolean districtId1,
      boolean districtId2,
      boolean districtId3,
      boolean districtId4,
      boolean districtId5,
      List<String> statuses,
      List<WorkZoneType> workZoneTypes,
      boolean hasDistrictFilter,
      boolean hasSearchFilter,
      boolean hasStatusFilter,
      boolean hasWorkZoneTypeFilter,
      @Nonnull Pageable pageable);
}
