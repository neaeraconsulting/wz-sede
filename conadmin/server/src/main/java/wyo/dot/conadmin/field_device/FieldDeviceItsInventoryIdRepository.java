package wyo.dot.conadmin.field_device;

import jakarta.validation.constraints.NotNull;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FieldDeviceItsInventoryIdRepository
    extends JpaRepository<FieldDeviceItsInventoryIdDbo, String> {
  @Query(
      "select f from FieldDeviceItsInventoryIdDbo f where f.fieldDeviceId = ?1 or f.itsInventoryDeviceId = ?2")
  Optional<FieldDeviceItsInventoryIdDbo> findByFieldDeviceIdOrItsInventoryDeviceId(
      String fieldDeviceId, @NotNull Long itsInventoryDeviceId);
}
