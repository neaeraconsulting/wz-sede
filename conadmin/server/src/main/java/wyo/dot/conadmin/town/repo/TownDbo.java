package wyo.dot.conadmin.town.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "town_choices", schema = "conadmin")
public class TownDbo {
  @Id
  @Column(name = "key", nullable = false)
  private Long id;

  @Column(name = "name", length = Integer.MAX_VALUE)
  private String name;
}
