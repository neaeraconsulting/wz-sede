package wyo.dot.conadmin.project.repo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.proxy.HibernateProxy;
import wyo.dot.conadmin.contractor.ContractorChoiceDbo;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;

/**
 * Represents one construction project, which can contain many road sections and delays/closures.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "projects_v2", schema = "conadmin")
public class ProjectDbo {
  @Id
  @SequenceGenerator(
      name = "conadmin.my_sequence",
      sequenceName = "my_sequence",
      schema = "conadmin",
      allocationSize = 1)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "conadmin.my_sequence")
  @Column(name = "key", nullable = false)
  private Long key;

  @Size(max = 50) @Column(name = "project_number", length = 50, nullable = false)
  private String projectNumber;

  @Size(max = 100) @Column(name = "name", length = 100, nullable = false)
  private String name;

  @Size(max = 1000) @Column(name = "description", length = 1000)
  private String description;

  @Size(max = 300) @Column(name = "hyperlink", length = 300)
  private String hyperlink;

  // TODO: convert to enum representation in model (not database)
  // Options:
  // A (Active), S (Suspended), D (Due Soon), X (Overdue)
  @Column(name = "status", nullable = false)
  private String status;

  // TODO: @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  @CreationTimestamp
  private Instant createdAt;

  // TODO: @LastModifiedDate
  @Column(name = "last_updated", nullable = false)
  @UpdateTimestamp
  private Instant lastUpdated;

  /**
   * Format yyyyMMdd
   */
  @Size(max = 8) @Column(name = "start_date", length = 8)
  private String startDate;

  /**
   * Format yyyyMMdd
   */
  @Size(max = 8) @Column(name = "completion_date", length = 8)
  private String completionDate;

  @Column(name = "contractor_fk")
  private Integer contractorFk;

  @ManyToOne
  @NotAudited
  @JoinColumn(name = "contractor_fk", insertable = false, updatable = false)
  private ContractorChoiceDbo contractor;

  @Size(max = 1000) @Column(name = "tmc_notes", length = 1000)
  private String tmcNotes;

  // In the previous implementation there are 5 districts
  // The data is represented like 12345 or 1-3-5 where a `-` indicates the project is not associated
  // with that district
  @Size(max = 5) @Column(name = "districts", length = 5, nullable = false)
  private String districts;

  @OneToOne(mappedBy = "project", cascade = CascadeType.ALL)
  @NotAudited
  private RoadEventDbo roadEvent;

  public void setRoadEvent(RoadEventDbo roadEvent) {
    this.roadEvent = roadEvent;
    roadEvent.setProject(this);
  }

  @OneToMany(mappedBy = "project")
  @NotAudited
  private Set<ProjectContactDbo> contacts = new LinkedHashSet<>();

  @Override
  public final boolean equals(Object o) {
    if (this == o) return true;
    if (o == null) return false;
    Class<?> oEffectiveClass =
        o instanceof HibernateProxy
            ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass()
            : o.getClass();
    Class<?> thisEffectiveClass =
        this instanceof HibernateProxy
            ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
            : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) return false;
    ProjectDbo that = (ProjectDbo) o;
    return getKey() != null && Objects.equals(getKey(), that.getKey());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy
        ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
        : getClass().hashCode();
  }

  public Integer getFirstDistrictId() {
    var districtIds = parseDistrictIds();
    var districtId = 0;
    if (!districtIds.isEmpty()) {
      // Most projects only have one district (according to production data), so we should default
      // to the first
      // district we find in the string
      districtId = districtIds.getFirst();
    }
    return districtId;
  }

  private List<Integer> parseDistrictIds() {
    // This is a known duplication of what's in the ProjectMapper, but for the sake of time and
    // simplicity I
    // have copy/pasted the implementation here. May be an easy refactor to do later to reduce code
    // duplication.
    if (districts == null || districts.isEmpty()) {
      return List.of();
    }
    List<Integer> result = new ArrayList<>();
    for (int i = 0; i < districts.length(); i++) {
      char c = districts.charAt(i);
      if (c >= '1' && c <= '5') {
        result.add(Character.getNumericValue(c));
      }
    }
    return result;
  }
}
