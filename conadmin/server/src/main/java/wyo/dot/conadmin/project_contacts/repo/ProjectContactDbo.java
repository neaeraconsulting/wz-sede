package wyo.dot.conadmin.project_contacts.repo;

import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.*;
import wyo.dot.conadmin.contact.repo.ContactChoiceDbo;
import wyo.dot.conadmin.contact_type.ContactTypeDbo;
import wyo.dot.conadmin.project.repo.ProjectDbo;

@Getter
@Setter
@Entity
@Table(name = "project_contacts", schema = "conadmin")
public class ProjectContactDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  @NotNull @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
  @JoinColumn(name = "contact_id", nullable = false)
  private ContactChoiceDbo contact;

  @NotNull @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @OnDelete(action = OnDeleteAction.RESTRICT)
  @JoinColumn(name = "contact_type_id", nullable = false)
  private ContactTypeDbo contactType;

  @NotNull @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "project_id", nullable = false)
  private ProjectDbo project;

  @ColumnDefault("CURRENT_TIMESTAMP")
  @Column(name = "created_at", nullable = false, updatable = false)
  @CreationTimestamp
  private Instant createdAt;

  @ColumnDefault("CURRENT_TIMESTAMP")
  @Column(name = "updated_at", nullable = false)
  @UpdateTimestamp
  private Instant updatedAt;
}
