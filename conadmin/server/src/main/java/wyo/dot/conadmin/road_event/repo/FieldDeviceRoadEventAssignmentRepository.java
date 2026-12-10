package wyo.dot.conadmin.road_event.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.field_device.FieldDeviceRoadEventAssignmentDbo;

@Repository
public interface FieldDeviceRoadEventAssignmentRepository
    extends JpaRepository<FieldDeviceRoadEventAssignmentDbo, Long> {

  @Query("select f from FieldDeviceRoadEventAssignmentDbo f where f.fieldDevice.id = ?1")
  List<FieldDeviceRoadEventAssignmentDbo> findByFieldDeviceId(String fieldDeviceId);

  @Transactional
  @Modifying
  @Query("delete from FieldDeviceRoadEventAssignmentDbo f where f.fieldDevice.id = ?1")
  void deleteByFieldDeviceId(String fieldDeviceId);

  @Transactional
  @Modifying
  void deleteByFieldDeviceIdAndRoadEventId(String fieldDeviceId, Long roadEventId);

  Optional<FieldDeviceRoadEventAssignmentDbo> findByFieldDevice_IdAndRoadEvent_Id(
      String deviceId, Long roadEventId);
}
