package wyo.dot.conadmin.field_device;

import static wyo.dot.conadmin.config.RequestIdFilter.REQUEST_ID_MDC_KEY;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapper;

@Slf4j
@RestController
@RequestMapping("/api/field-devices")
@RequiredArgsConstructor
public class FieldDeviceController {
  private final FieldDeviceService fieldDeviceService;
  private final FieldDeviceDboMapper fieldDeviceDboMapper;

  @GetMapping("/{id}")
  @Operation(
      summary = "Get a field device by ID",
      description = "Returns a single field device by ID.",
      operationId = "getFieldDeviceById")
  @ResponseStatus(HttpStatus.OK)
  public FieldDeviceDto getById(@PathVariable String id) {
    return fieldDeviceDboMapper.toDto(fieldDeviceService.getDevice(id));
  }

  @GetMapping
  @Operation(
      summary = "List Field Devices",
      description = "Returns a list of all field devices with sorting, filtering, and pagination.",
      operationId = "listFieldDevices")
  @ResponseStatus(HttpStatus.OK)
  public Page<FieldDeviceDto> list(
      @PageableDefault(page = 0, size = 20, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return fieldDeviceDboMapper.toDtos(fieldDeviceService.listDevices(pageable));
  }

  @GetMapping("/unassigned")
  @Operation(
      summary = "List Unassigned Field Devices",
      description =
          "Returns a list of all unassigned field devices with sorting, filtering, and pagination.",
      operationId = "listUnassignedFieldDevices")
  @ResponseStatus(HttpStatus.OK)
  public Page<FieldDeviceDto> listUnassigned(
      @PageableDefault(page = 0, size = 20) Pageable pageable) {
    return fieldDeviceDboMapper.toDtos(fieldDeviceService.listUnassignedDevices(pageable));
  }

  @PutMapping(path = "/{id}")
  @Operation(
      summary = "Update a field device",
      description =
          "Updates a single field device by ID and returns the updated state of the field device.",
      operationId = "updateFieldDevice")
  @ResponseStatus(HttpStatus.OK)
  public FieldDeviceDto update(
      @PathVariable String id, @Valid @RequestBody FieldDeviceUpdateDto updateDto) {
    log.info("Updating field device {}", id);
    return fieldDeviceDboMapper.toDto(
        fieldDeviceService.updateDevice(id, updateDto, MDC.get(REQUEST_ID_MDC_KEY)));
  }

  @PostMapping("/{deviceId}/assign-project/{projectId}")
  @Operation(
      summary = "Assign a field device to a project",
      description = "Assigns a field device to a project by ID.",
      operationId = "assignDeviceToProject")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void assignDeviceToProject(@PathVariable String deviceId, @PathVariable Long projectId) {
    log.info("Assigning field device {} to project {}", deviceId, projectId);
    fieldDeviceService.assignDeviceToProject(deviceId, projectId);
  }

  @PostMapping("/{deviceId}/unassign-project/{projectId}")
  @Operation(
      summary = "Unassign a field device from a project",
      description = "Unassigns a field device from a project by ID.",
      operationId = "unassignDeviceFromProject")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unassignDeviceFromProject(
      @PathVariable String deviceId, @PathVariable Long projectId) {
    log.info("Unassigning field device {} from project {}", deviceId, projectId);
    fieldDeviceService.unassignDeviceFromProject(deviceId, projectId);
  }

  @PostMapping("/{deviceId}/assign-road-event/{roadEventId}")
  @Operation(
      summary = "Assign a field device to a road event",
      description = "Assigns a field device to a road event by ID.",
      operationId = "assignDeviceToRoadEvent")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void assignDeviceToRoadEvent(
      @PathVariable String deviceId, @PathVariable Long roadEventId) {
    log.info("Assigning field device {} to road event {}", deviceId, roadEventId);
    fieldDeviceService.assignDeviceToRoadEvent(deviceId, roadEventId);
  }

  @PostMapping("/{deviceId}/unassign-road-event/{roadEventId}")
  @Operation(
      summary = "Unassign a field device from a road event",
      description = "Unassigns a field device from a road event by ID.",
      operationId = "unassignDeviceFromRoadEvent")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unassignDeviceFromRoadEvent(
      @PathVariable String deviceId, @PathVariable Long roadEventId) {
    log.info("Unassigning field device {} from road event {}", deviceId, roadEventId);
    fieldDeviceService.unassignDeviceFromRoadEvent(deviceId, roadEventId);
  }
}
