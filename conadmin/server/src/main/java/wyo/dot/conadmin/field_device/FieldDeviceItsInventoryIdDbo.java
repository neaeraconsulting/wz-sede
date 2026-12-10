package wyo.dot.conadmin.field_device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@Entity
@Table(name = "field_device_its_inventory_ids", schema = "conadmin")
public class FieldDeviceItsInventoryIdDbo {
  @Id
  @Column(name = "field_device_id", nullable = false, length = Integer.MAX_VALUE)
  private String fieldDeviceId;

  @NotNull @Column(name = "its_inventory_device_id", nullable = false)
  private Long itsInventoryDeviceId;

  @Column(name = "created_at", nullable = false, updatable = false)
  @CreationTimestamp
  private Instant createdAt;

  @Column(name = "last_updated_at", nullable = false)
  @UpdateTimestamp
  private Instant lastUpdatedAt;
}
