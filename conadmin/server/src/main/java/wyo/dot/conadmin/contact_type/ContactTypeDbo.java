package wyo.dot.conadmin.contact_type;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;

@Getter
@Setter
@Entity
@Table(name = "contact_type", schema = "conadmin")
public class ContactTypeDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Integer id;

  @NotNull @Column(name = "code", nullable = false, length = 1)
  private String code;

  @Size(max = 120) @NotNull @Column(name = "name", nullable = false, length = 120)
  private String name;

  @OneToMany
  @JoinColumn(name = "contact_type_id")
  private Set<ProjectContactDbo> projectContacts = new LinkedHashSet<>();
}
