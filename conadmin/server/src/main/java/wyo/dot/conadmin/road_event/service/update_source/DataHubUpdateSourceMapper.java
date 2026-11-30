package wyo.dot.conadmin.road_event.service.update_source;

import java.util.Set;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import wyo.dot.conadmin.mappers.TimestampMapper;
import wyo.dot.conadmin.road_event.repo.ContactInfoDbo;
import wyo.dot.conadmin.road_event.repo.FieldDeviceSummaryDbo;
import wyo.dot.conadmin.road_event.repo.RecordingSummaryDbo;
import wyo.dot.conadmin.road_event.repo.ReportSummaryDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventUpdateSourceDbo;
import wyo.dot.conadmin.road_event.repo.UpdateSourceType;
import wyo.dot.protobuf.ContactInfo;
import wyo.dot.protobuf.DataHubUpdateSource;

@Mapper(
    uses = {TimestampMapper.class},
    componentModel = MappingConstants.ComponentModel.SPRING)
public interface DataHubUpdateSourceMapper {

  default RoadEventUpdateSourceDbo mapUpdateSource(
      DataHubUpdateSource source, RoadEventDbo roadEvent, long requestId) {
    var updateSource = new RoadEventUpdateSourceDbo();
    updateSource.setRoadEvent(roadEvent);
    updateSource.setRequestId(requestId);

    switch (source.getSourceCase()) {
      case REPORT_SUMMARY -> {
        updateSource.setSourceType(UpdateSourceType.REPORT_SUMMARY);
        updateSource.setReportSummary(mapReportSummary(source.getReportSummary(), updateSource));
      }
      case RECORDING_SUMMARY -> {
        updateSource.setSourceType(UpdateSourceType.RECORDING_SUMMARY);
        updateSource.setRecordingSummary(
            mapRecordingSummary(source.getRecordingSummary(), updateSource));
      }
      case FIELD_DEVICE_SUMMARIES -> {
        updateSource.setSourceType(UpdateSourceType.FIELD_DEVICE_SUMMARIES);
        for (var deviceSummary : source.getFieldDeviceSummaries().getFieldDeviceSummaryList()) {
          /*
           * Important: the incoming proto's FieldDevice contains an external id which may not
           * exist in our local field_devices table. To avoid FK violations we store the
           * external_device_id and deliberately do NOT map the proto.device.id into the
           * fieldDeviceId FK column. This avoids referential
           * integrity errors when the device is unknown locally.
           */
          var fds = mapFieldDeviceSummary(deviceSummary, updateSource);
          fds.setFieldDeviceId(null); // ensure we do not write a non-existent FK
          updateSource.getFieldDeviceSummaries().add(fds);
        }
      }
      default -> throw new IllegalArgumentException("Unexpected value: " + source.getSourceCase());
    }

    return updateSource;
  }

  @AfterMapping
  default void mapUpdateSources(
      @MappingTarget RoadEventDbo roadEventDbo, DataHubUpdateSource source, long requestId) {
    roadEventDbo.setUpdateSources(Set.of(mapUpdateSource(source, roadEventDbo, requestId)));
  }

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "updateSource", source = "updateSource")
  @Mapping(target = "externalReportId", source = "reportSummary.id")
  @Mapping(
      target = "contactInfo.phoneCountryCode",
      source = "reportSummary.contactInfo.phoneNumber.countryCode")
  @Mapping(
      target = "contactInfo.phoneAreaCode",
      source = "reportSummary.contactInfo.phoneNumber.areaCode")
  @Mapping(
      target = "contactInfo.phoneNumber",
      source = "reportSummary.contactInfo.phoneNumber.number")
  ReportSummaryDbo mapReportSummary(
      wyo.dot.protobuf.ReportSummary reportSummary, RoadEventUpdateSourceDbo updateSource);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "updateSource", source = "updateSource")
  @Mapping(target = "externalRecordingId", source = "recordingSummary.id")
  @Mapping(
      target = "contactInfo.phoneCountryCode",
      source = "recordingSummary.contactInfo.phoneNumber.countryCode")
  @Mapping(
      target = "contactInfo.phoneAreaCode",
      source = "recordingSummary.contactInfo.phoneNumber.areaCode")
  @Mapping(
      target = "contactInfo.phoneNumber",
      source = "recordingSummary.contactInfo.phoneNumber.number")
  RecordingSummaryDbo mapRecordingSummary(
      wyo.dot.protobuf.RecordingSummary recordingSummary, RoadEventUpdateSourceDbo updateSource);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "updateSource", source = "updateSource")
  @Mapping(target = "externalDeviceId", source = "fieldDeviceSummary.id")
  // Do NOT map device.id -> fieldDeviceId to avoid FK issues for devices not present locally.
  @Mapping(target = "fieldDeviceId", ignore = true)
  @Mapping(target = "updateDate", source = "fieldDeviceSummary.updateDate")
  FieldDeviceSummaryDbo mapFieldDeviceSummary(
      wyo.dot.protobuf.FieldDeviceSummary fieldDeviceSummary,
      RoadEventUpdateSourceDbo updateSource);

  @Mapping(target = "phoneAreaCode", source = "phoneNumber.areaCode")
  @Mapping(target = "phoneNumber", source = "phoneNumber.number")
  @Mapping(target = "phoneCountryCode", source = "phoneNumber.countryCode")
  ContactInfoDbo protoToDbo(ContactInfo proto);

  RoadEventUpdateSourceGetDto toGetDto(RoadEventUpdateSourceDbo updateSource);
}
