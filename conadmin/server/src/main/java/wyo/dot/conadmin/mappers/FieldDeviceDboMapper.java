package wyo.dot.conadmin.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ValueMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceDto;
import wyo.dot.conadmin.field_device.FieldDeviceRoadEventAssignmentDbo;
import wyo.dot.conadmin.field_device.FieldDeviceUpdateDto;
import wyo.dot.protobuf.FieldDevice;

@Mapper(uses = {LatLngMapper.class, BBoxMapper.class, GeometryMapper.class})
public interface FieldDeviceDboMapper {

  @Mapping(target = "type", source = "deviceCase")
  @Mapping(target = "status", source = "coreDetails.deviceStatus")
  @Mapping(target = "geoJSON", source = "fieldDevice.geometry")
  @Mapping(source = "coreDetails.serialNumber", target = "serialNumber")
  @Mapping(source = "coreDetails.model", target = "model")
  @Mapping(source = "coreDetails.make", target = "make")
  @Mapping(source = "coreDetails.firmwareVersion", target = "firmwareVersion")
  @Mapping(source = "coreDetails.name", target = "name")
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  FieldDeviceDbo toEntityFromProto(FieldDevice fieldDevice);

  @ValueMapping(source = "FIELD_DEVICE_STATUS_OK", target = "OK")
  @ValueMapping(source = "FIELD_DEVICE_STATUS_ERROR", target = "ERROR")
  @ValueMapping(source = "FIELD_DEVICE_STATUS_WARNING", target = "WARNING")
  @ValueMapping(source = "FIELD_DEVICE_STATUS_UNKNOWN", target = "UNKNOWN")
  @ValueMapping(source = "FIELD_DEVICE_STATUS_INACTIVE", target = "INACTIVE")
  @ValueMapping(source = "FIELD_DEVICE_STATUS_OFFLINE", target = "OFFLINE")
  FieldDeviceDbo.FieldDeviceStatus toEntityFromProto(FieldDevice.FieldDeviceStatus status);

  @InheritInverseConfiguration
  FieldDevice.FieldDeviceStatus toProtoFromEntity(FieldDeviceDbo.FieldDeviceStatus fieldDevice);

  @ValueMapping(source = "ARROW_BOARD", target = "ARROW_BOARD")
  @ValueMapping(source = "CAMERA", target = "CAMERA")
  @ValueMapping(source = "DYNAMIC_MESSAGE_SIGN", target = "DYNAMIC_MESSAGE_SIGN")
  @ValueMapping(source = "FLASHING_BEACON", target = "FLASHING_BEACON")
  @ValueMapping(source = "HYBRID_SIGN", target = "HYBRID_SIGN")
  @ValueMapping(source = "LOCATION_MARKER", target = "LOCATION_MARKER")
  @ValueMapping(source = "TRAFFIC_SENSOR", target = "TRAFFIC_SENSOR")
  @ValueMapping(source = "TRAFFIC_SIGNAL", target = "TRAFFIC_SIGNAL")
  @ValueMapping(source = "MOBILE_VEHICLE", target = "MOBILE_VEHICLE")
  @ValueMapping(source = "FIELD_WORKER", target = "FIELD_WORKER")
  @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.THROW_EXCEPTION)
  FieldDeviceDbo.FieldDeviceType mapDeviceType(FieldDevice.DeviceCase fieldDevice);

  FieldDeviceDto toDto(FieldDeviceDbo fieldDeviceDbo);

  default Page<FieldDeviceDto> toDtos(Page<FieldDeviceDbo> fieldDeviceDboList) {
    return new PageImpl<>(
        fieldDeviceDboList.map(this::toDto).getContent(),
        fieldDeviceDboList.getPageable(),
        fieldDeviceDboList.getTotalElements());
  }

  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  FieldDeviceDbo partialUpdate(
      FieldDeviceUpdateDto fieldDeviceDto, @MappingTarget FieldDeviceDbo fieldDeviceDbo);

  @Mapping(target = "firmwareVersion", source = "dbo.fieldDevice.firmwareVersion")
  @Mapping(target = "createdAt", source = "dbo.fieldDevice.createdAt")
  @Mapping(target = "lastUpdatedAt", source = "dbo.fieldDevice.lastUpdatedAt")
  @Mapping(target = "geoJSON", source = "dbo.fieldDevice.geoJSON")
  @Mapping(target = "make", source = "dbo.fieldDevice.make")
  @Mapping(target = "model", source = "dbo.fieldDevice.model")
  @Mapping(target = "name", source = "dbo.fieldDevice.name")
  @Mapping(target = "serialNumber", source = "dbo.fieldDevice.serialNumber")
  @Mapping(target = "status", source = "dbo.fieldDevice.status")
  @Mapping(target = "type", source = "dbo.fieldDevice.type")
  FieldDeviceDto fromDbo(FieldDeviceRoadEventAssignmentDbo dbo);
}
