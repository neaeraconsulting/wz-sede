package wyo.dot.conadmin.field_device;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import wyo.dot.conadmin.common.InvalidMessageException;
import wyo.dot.protobuf.CreateFieldDevice;
import wyo.dot.protobuf.UpdateFieldDevice;

public interface FieldDeviceService {

  FieldDeviceDbo addDevice(@NonNull CreateFieldDevice device, @NonNull String requestId);

  FieldDeviceDbo updateDevice(@NonNull UpdateFieldDevice device, @NonNull String requestId)
      throws InvalidMessageException;

  FieldDeviceDbo getDevice(@NonNull String deviceId);

  FieldDeviceItsInventoryIdDbo getFieldDeviceInventoryId(@NonNull String deviceId);

  void addFieldDeviceInventoryId(@NonNull String deviceId, @NonNull Long inventoryId);

  void updateFieldDeviceInventoryId(@NonNull String deviceId, @NonNull Long inventoryId);

  Page<FieldDeviceDbo> listDevices(Pageable pageable);

  Page<FieldDeviceDbo> listUnassignedDevices(Pageable pageable);

  FieldDeviceDbo updateDevice(String id, @Valid FieldDeviceUpdateDto updateDto, String requestId);

  List<FieldDeviceDbo> findByIds(List<String> linkedFieldDeviceIdsList);

  void assignDeviceToRoadEvent(String deviceId, Long roadEventId);

  void unassignDeviceFromRoadEvent(String deviceId, Long roadEventId);

  void assignDeviceToProject(String deviceId, Long projectId);

  void unassignDeviceFromProject(String deviceId, Long projectId);
}
