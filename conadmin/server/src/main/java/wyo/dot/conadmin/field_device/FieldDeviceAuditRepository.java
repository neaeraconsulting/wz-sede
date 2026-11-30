package wyo.dot.conadmin.field_device;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FieldDeviceAuditRepository extends JpaRepository<FieldDeviceAuditDbo, Long> {
  @Query("select f from FieldDeviceAuditDbo f where f.device.id = ?1")
  List<FieldDeviceAuditDbo> findByDeviceId(String deviceId);
}
