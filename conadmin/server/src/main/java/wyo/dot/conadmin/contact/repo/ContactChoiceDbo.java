package wyo.dot.conadmin.contact.repo;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;

@Getter
@Setter
@Entity
@Table(name = "contact_choices_v2", schema = "conadmin")
public class ContactChoiceDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "key", nullable = false)
  private Integer id;

  @Column(name = "active")
  private boolean active = true;

  @Column(name = "last_name", length = Integer.MAX_VALUE)
  private String lastName;

  @Column(name = "first_name", length = Integer.MAX_VALUE)
  private String firstName;

  @Column(name = "phone", length = Integer.MAX_VALUE)
  private String phone;

  @Column(name = "email", length = Integer.MAX_VALUE)
  private String email;

  @ColumnDefault("CURRENT_TIMESTAMP")
  @Column(name = "created_at", nullable = false, updatable = false)
  @CreationTimestamp
  private Instant createdAt;

  @ColumnDefault("CURRENT_TIMESTAMP")
  @Column(name = "updated_at", nullable = false)
  @UpdateTimestamp
  private Instant updatedAt;

  @OneToMany(mappedBy = "contact")
  private Set<ProjectContactDbo> projectContacts = new LinkedHashSet<>();
}
