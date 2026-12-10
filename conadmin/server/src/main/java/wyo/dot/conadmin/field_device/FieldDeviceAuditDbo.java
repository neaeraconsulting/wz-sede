package wyo.dot.conadmin.field_device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

@Entity
@Getter
@Setter
@Table(name = "field_device_audits", schema = "conadmin")
public class FieldDeviceAuditDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "device_id", nullable = false)
  private FieldDeviceDbo device;

  @Column(name = "message_id", nullable = false)
  private String messageId;

  @Column(name = "update_timestamp", nullable = false)
  @UpdateTimestamp
  private Instant updateTimestamp;

  @Column(name = "update_type", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private UpdateType updateType;

  @Column(name = "update_source", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private UpdateSource updateSource;

  public enum UpdateSource {
    DATAHUB,
    TMC_OPERATOR
  }

  public enum UpdateType {
    CREATE,
    UPDATE,
    DELETE
  }
}
