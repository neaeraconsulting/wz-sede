package wyo.dot.conadmin.field_device;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FieldDeviceRepository extends JpaRepository<FieldDeviceDbo, String> {
  @Query(
      """
    SELECT DISTINCT fd FROM FieldDeviceDbo fd
    LEFT JOIN FieldDeviceRoadEventAssignmentDbo fra ON fra.fieldDevice.id = fd.id
    WHERE fra.id IS NULL
    """)
  Page<FieldDeviceDbo> findUnassignedDevices(Pageable pageable);
}
