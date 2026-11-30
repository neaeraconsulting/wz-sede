package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

/**
 * The delay choice provides standardized
 * descriptions for delays caused by construction and construction-related activities.
 */
@Getter
@Setter
@Entity
@Table(name = "delay_choices_v2", schema = "conadmin")
public class DelayChoicesV2 {

  @Id
  @Column(name = "code", nullable = false, precision = 5)
  private BigDecimal id;

  /*
   * Indicates whether this delay choice is currently enabled for use.
   */
  @Column(name = "enabled")
  private Boolean enabled;

  /*
   * Indicates the order in which this delay choice should be presented
   * relative to other delay choices in the UI.
   */
  @Column(name = "sort_order", precision = 5)
  private BigDecimal sortOrder;

  /*
   * A brief description of the delay choice.
   */
  @Size(max = 20) @Column(name = "short_desc", length = 20)
  private String shortDesc;

  /*
   * A more detailed description of the delay choice.
   */
  @Size(max = 100) @Column(name = "description", length = 100)
  private String description;

  /*
   * The date and time when this delay choice was copied or created.
   */
  @Column(name = "copy_date")
  private Instant copyDate;
}
