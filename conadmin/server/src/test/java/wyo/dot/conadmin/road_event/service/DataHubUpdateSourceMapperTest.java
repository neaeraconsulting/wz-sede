package wyo.dot.conadmin.road_event.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wyo.dot.conadmin.mappers.TimestampMapperImpl;
import wyo.dot.conadmin.road_event.repo.ContactInfoDbo;
import wyo.dot.conadmin.road_event.repo.FieldDeviceSummaryDbo;
import wyo.dot.conadmin.road_event.repo.RecordingSummaryDbo;
import wyo.dot.conadmin.road_event.repo.ReportSummaryDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventUpdateSourceDbo;
import wyo.dot.conadmin.road_event.repo.UpdateSourceType;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapper;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapperImpl;
import wyo.dot.conadmin.road_event.service.update_source.RoadEventUpdateSourceGetDto;
import wyo.dot.conadmin.util.CommonProtoFixtures;
import wyo.dot.protobuf.ContactInfo;
import wyo.dot.protobuf.DataHubUpdateSource;
import wyo.dot.protobuf.FieldDeviceSummaryArray;
import wyo.dot.protobuf.PhoneNumber;

@ExtendWith(SpringExtension.class)
@Import(value = {DataHubUpdateSourceMapperImpl.class, TimestampMapperImpl.class})
class DataHubUpdateSourceMapperTest {

  @Autowired private DataHubUpdateSourceMapper mapper;
  private final Faker faker = new Faker();

  // MapUpdateSource Tests
  @Test
  void mapUpdateSource_shouldMapReportSummarySourceType() {
    // Given
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(faker.number().randomNumber());
    var requestId = faker.number().numberBetween(1, Long.MAX_VALUE);

    var reportSummary =
        wyo.dot.protobuf.ReportSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.name().title())
            .setDescription(faker.lorem().sentence())
            .setTimestamp(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .build();

    var source = DataHubUpdateSource.newBuilder().setReportSummary(reportSummary).build();

    // When
    RoadEventUpdateSourceDbo result = mapper.mapUpdateSource(source, roadEvent, requestId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getRoadEvent()).isEqualTo(roadEvent);
    assertThat(result.getRequestId()).isEqualTo(requestId);
    assertThat(result.getSourceType()).isEqualTo(UpdateSourceType.REPORT_SUMMARY);
    assertNotNull(result.getReportSummary());
    assertNull(result.getRecordingSummary());
    assertThat(result.getFieldDeviceSummaries()).isEmpty();
    assertThat(result.getReportSummary().getTimestamp().getEpochSecond())
        .isEqualTo(reportSummary.getTimestamp().getSeconds());

    ReportSummaryDbo mappedReport = result.getReportSummary();
    assertThat(mappedReport.getExternalReportId()).isEqualTo(reportSummary.getId());
    assertThat(mappedReport.getUpdateSource()).isEqualTo(result);
  }

  @Test
  void mapUpdateSource_shouldMapRecordingSummarySourceType() {
    // Given
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(faker.number().randomNumber());
    var requestId = faker.number().numberBetween(1, Long.MAX_VALUE);

    var recordingSummary =
        wyo.dot.protobuf.RecordingSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.name().title())
            .setDescription(faker.lorem().sentence())
            .setTimestamp(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .build();

    var source = DataHubUpdateSource.newBuilder().setRecordingSummary(recordingSummary).build();

    // When
    RoadEventUpdateSourceDbo result = mapper.mapUpdateSource(source, roadEvent, requestId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getRoadEvent()).isEqualTo(roadEvent);
    assertThat(result.getRequestId()).isEqualTo(requestId);
    assertThat(result.getSourceType()).isEqualTo(UpdateSourceType.RECORDING_SUMMARY);
    assertThat(result.getRecordingSummary()).isNotNull();
    assertThat(result.getReportSummary()).isNull();
    assertThat(result.getFieldDeviceSummaries()).isEmpty();
    assertThat(result.getRecordingSummary().getTimestamp().getEpochSecond())
        .isEqualTo(recordingSummary.getTimestamp().getSeconds());

    RecordingSummaryDbo mappedRecording = result.getRecordingSummary();
    assertThat(mappedRecording.getExternalRecordingId()).isEqualTo(recordingSummary.getId());
    assertThat(mappedRecording.getUpdateSource()).isEqualTo(result);
  }

  @Test
  void mapUpdateSource_shouldMapFieldDeviceSummariesSourceType() {
    // Given
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(faker.number().randomNumber());
    var requestId = faker.number().numberBetween(1, Long.MAX_VALUE);

    var fieldDeviceSummary1 =
        wyo.dot.protobuf.FieldDeviceSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setUpdateDate(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .build();

    var fieldDeviceSummary2 =
        wyo.dot.protobuf.FieldDeviceSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setUpdateDate(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .build();

    var fieldDeviceList =
        FieldDeviceSummaryArray.newBuilder()
            .addAllFieldDeviceSummary(Arrays.asList(fieldDeviceSummary1, fieldDeviceSummary2))
            .build();

    var source = DataHubUpdateSource.newBuilder().setFieldDeviceSummaries(fieldDeviceList).build();

    // When
    RoadEventUpdateSourceDbo result = mapper.mapUpdateSource(source, roadEvent, requestId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getRoadEvent()).isEqualTo(roadEvent);
    assertThat(result.getRequestId()).isEqualTo(requestId);
    assertThat(result.getSourceType()).isEqualTo(UpdateSourceType.FIELD_DEVICE_SUMMARIES);
    assertThat(result.getFieldDeviceSummaries()).hasSize(2);
    assertThat(result.getReportSummary()).isNull();
    assertThat(result.getRecordingSummary()).isNull();

    List<FieldDeviceSummaryDbo> mappedDevices = result.getFieldDeviceSummaries();
    assertThat(mappedDevices.getFirst().getExternalDeviceId())
        .isEqualTo(fieldDeviceSummary1.getId());
    assertThat(mappedDevices.getFirst().getUpdateDate().getEpochSecond())
        .isEqualTo(fieldDeviceSummary1.getUpdateDate().getSeconds());
    assertThat(mappedDevices.getFirst().getFieldDeviceId())
        .isNull(); // Should be null to avoid FK issues
    assertThat(mappedDevices.getFirst().getUpdateSource()).isEqualTo(result);

    assertThat(mappedDevices.getLast().getExternalDeviceId())
        .isEqualTo(fieldDeviceSummary2.getId());
    assertThat(mappedDevices.getLast().getUpdateDate().getEpochSecond())
        .isEqualTo(fieldDeviceSummary2.getUpdateDate().getSeconds());
    assertThat(mappedDevices.getLast().getFieldDeviceId())
        .isNull(); // Should be null to avoid FK issues
    assertThat(mappedDevices.getLast().getUpdateSource()).isEqualTo(result);
  }

  // Individual mapping method tests
  @Test
  void mapReportSummary_shouldMapProtoToEntity() {
    // Given
    var updateSource = new RoadEventUpdateSourceDbo();
    var phoneNumber =
        PhoneNumber.newBuilder()
            .setCountryCode(1)
            .setAreaCode(307)
            .setNumber(faker.phoneNumber().subscriberNumber(7))
            .build();
    var contactInfo = ContactInfo.newBuilder().setPhoneNumber(phoneNumber).build();
    var reportSummary =
        wyo.dot.protobuf.ReportSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.name().title())
            .setDescription(faker.lorem().sentence())
            .setTimestamp(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .setContactInfo(contactInfo)
            .build();

    // When
    ReportSummaryDbo result = mapper.mapReportSummary(reportSummary, updateSource);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isNull(); // Should be ignored
    assertThat(result.getExternalReportId()).isEqualTo(reportSummary.getId());
    assertThat(result.getName()).isEqualTo(reportSummary.getName());
    assertThat(result.getDescription()).isEqualTo(reportSummary.getDescription());
    assertThat(result.getTimestamp().getEpochSecond())
        .isEqualTo(reportSummary.getTimestamp().getSeconds());
    assertThat(result.getUpdateSource()).isEqualTo(updateSource);

    // Assert contact info is mapped
    assertThat(result.getContactInfo()).isNotNull();
    assertThat(result.getContactInfo().getPhoneCountryCode())
        .isEqualTo(phoneNumber.getCountryCode());
    assertThat(result.getContactInfo().getPhoneAreaCode()).isEqualTo(phoneNumber.getAreaCode());
    assertThat(result.getContactInfo().getPhoneNumber()).isEqualTo(phoneNumber.getNumber());
  }

  @Test
  void mapRecordingSummary_shouldMapProtoToEntity() {
    // Given
    var updateSource = new RoadEventUpdateSourceDbo();
    var phoneNumber =
        PhoneNumber.newBuilder()
            .setCountryCode(1)
            .setAreaCode(307)
            .setNumber(faker.phoneNumber().subscriberNumber(7))
            .build();
    var contactInfo = ContactInfo.newBuilder().setPhoneNumber(phoneNumber).build();
    var recordingSummary =
        wyo.dot.protobuf.RecordingSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.name().title())
            .setDescription(faker.lorem().sentence())
            .setTimestamp(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .setContactInfo(contactInfo)
            .build();

    // When
    RecordingSummaryDbo result = mapper.mapRecordingSummary(recordingSummary, updateSource);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isNull(); // Should be ignored
    assertThat(result.getExternalRecordingId()).isEqualTo(recordingSummary.getId());
    assertThat(result.getName()).isEqualTo(recordingSummary.getName());
    assertThat(result.getTimestamp().getEpochSecond())
        .isEqualTo(recordingSummary.getTimestamp().getSeconds());
    assertThat(result.getDescription()).isEqualTo(recordingSummary.getDescription());
    assertThat(result.getUpdateSource()).isEqualTo(updateSource);

    // Assert contact info is mapped
    assertThat(result.getContactInfo()).isNotNull();
    assertThat(result.getContactInfo().getPhoneCountryCode())
        .isEqualTo(phoneNumber.getCountryCode());
    assertThat(result.getContactInfo().getPhoneAreaCode()).isEqualTo(phoneNumber.getAreaCode());
    assertThat(result.getContactInfo().getPhoneNumber()).isEqualTo(phoneNumber.getNumber());
  }

  @Test
  void mapFieldDeviceSummary_shouldMapProtoToEntity() {
    // Given
    var updateSource = new RoadEventUpdateSourceDbo();
    var fieldDeviceSummary =
        wyo.dot.protobuf.FieldDeviceSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .setUpdateDate(CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond()))
            .build();

    // When
    FieldDeviceSummaryDbo result = mapper.mapFieldDeviceSummary(fieldDeviceSummary, updateSource);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isNull(); // Should be ignored
    assertThat(result.getExternalDeviceId()).isEqualTo(fieldDeviceSummary.getId());
    assertThat(result.getUpdateDate().getEpochSecond())
        .isEqualTo(fieldDeviceSummary.getUpdateDate().getSeconds());
    assertThat(result.getFieldDeviceId()).isNull(); // Should be ignored to avoid FK issues
    assertThat(result.getUpdateSource()).isEqualTo(updateSource);
  }

  @Test
  void protoToDbo_shouldMapContactInfoProtoToEntity() {
    // Given
    var phoneNumber =
        PhoneNumber.newBuilder()
            .setAreaCode(faker.number().numberBetween(100, 999))
            .setNumber(faker.phoneNumber().subscriberNumber())
            .setCountryCode(faker.number().numberBetween(1, 9))
            .build();

    var contactInfo = ContactInfo.newBuilder().setPhoneNumber(phoneNumber).build();

    // When
    ContactInfoDbo result = mapper.protoToDbo(contactInfo);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getPhoneAreaCode()).isEqualTo(phoneNumber.getAreaCode());
    assertThat(result.getPhoneNumber()).isEqualTo(phoneNumber.getNumber());
    assertThat(result.getPhoneCountryCode()).isEqualTo(phoneNumber.getCountryCode());
  }

  // Null handling tests
  @Test
  void mapReportSummary_shouldHandleNullInputs() {
    // When
    ReportSummaryDbo result = mapper.mapReportSummary(null, null);

    // Then
    assertThat(result).isNull();
  }

  @Test
  void mapRecordingSummary_shouldHandleNullInputs() {
    // When
    RecordingSummaryDbo result = mapper.mapRecordingSummary(null, null);

    // Then
    assertThat(result).isNull();
  }

  @Test
  void mapFieldDeviceSummary_shouldHandleNullInputs() {
    // When
    FieldDeviceSummaryDbo result = mapper.mapFieldDeviceSummary(null, null);

    // Then
    assertThat(result).isNull();
  }

  @Test
  void protoToDbo_shouldHandleNullContactInfo() {
    // When
    ContactInfoDbo result = mapper.protoToDbo(null);

    // Then
    assertThat(result).isNull();
  }

  @Test
  void protoToDbo_shouldHandleContactInfoWithNullPhoneNumber() {
    // Given
    var contactInfo = ContactInfo.newBuilder().build(); // No phone number set

    // When
    ContactInfoDbo result = mapper.protoToDbo(contactInfo);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getPhoneAreaCode()).isNull();
    assertThat(result.getPhoneNumber()).isNull();
    assertThat(result.getPhoneCountryCode()).isNull();
  }

  // Edge case tests
  @Test
  void mapUpdateSource_shouldHandleEmptyFieldDeviceSummariesList() {
    // Given
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(faker.number().randomNumber());
    var requestId = faker.number().numberBetween(1, Long.MAX_VALUE);

    var fieldDeviceList = FieldDeviceSummaryArray.newBuilder().build(); // Empty list

    var source = DataHubUpdateSource.newBuilder().setFieldDeviceSummaries(fieldDeviceList).build();

    // When
    RoadEventUpdateSourceDbo result = mapper.mapUpdateSource(source, roadEvent, requestId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getSourceType()).isEqualTo(UpdateSourceType.FIELD_DEVICE_SUMMARIES);
    assertThat(result.getFieldDeviceSummaries()).isEmpty();
  }

  @Test
  void mapUpdateSource_shouldSetFieldDeviceIdToNull() {
    // Given - this test specifically verifies the FK avoidance logic
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(faker.number().randomNumber());
    var requestId = faker.number().numberBetween(1, Long.MAX_VALUE);

    var fieldDeviceSummary =
        wyo.dot.protobuf.FieldDeviceSummary.newBuilder()
            .setId(faker.number().randomNumber())
            .build();

    var fieldDeviceList =
        FieldDeviceSummaryArray.newBuilder().addFieldDeviceSummary(fieldDeviceSummary).build();

    var source = DataHubUpdateSource.newBuilder().setFieldDeviceSummaries(fieldDeviceList).build();

    // When
    RoadEventUpdateSourceDbo result = mapper.mapUpdateSource(source, roadEvent, requestId);

    // Then - Verify that fieldDeviceId is explicitly set to null after mapping
    assertThat(result.getFieldDeviceSummaries()).hasSize(1);
    FieldDeviceSummaryDbo mappedDevice = result.getFieldDeviceSummaries().getFirst();
    assertThat(mappedDevice.getFieldDeviceId()).isNull();
    assertThat(mappedDevice.getExternalDeviceId()).isEqualTo(fieldDeviceSummary.getId());
  }

  @Test
  void mapUpdateSource_shouldThrowExceptionForUnknownSourceType() {
    // Given
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(faker.number().randomNumber());
    var requestId = faker.number().numberBetween(1, Long.MAX_VALUE);

    var source = DataHubUpdateSource.newBuilder().build(); // SOURCE_NOT_SET

    // When & Then
    var exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> mapper.mapUpdateSource(source, roadEvent, requestId));
    assertThat(exception.getMessage()).contains("Unexpected value: " + source.getSourceCase());
  }

  @Test
  void toGetDto_shouldMapDboToDto() {
    // Given
    var dbo = new RoadEventUpdateSourceDbo();
    dbo.setId(faker.number().randomNumber());
    dbo.setRequestId(faker.number().randomNumber());
    dbo.setSourceType(UpdateSourceType.REPORT_SUMMARY);
    var now = Instant.now();
    dbo.setCreatedAt(now);

    // Create a ReportSummary with ContactInfo to test nested mapping
    var reportSummary = new ReportSummaryDbo();
    reportSummary.setId(faker.number().randomNumber());
    reportSummary.setExternalReportId(faker.number().randomNumber());
    reportSummary.setName(faker.name().title());
    reportSummary.setDescription(faker.lorem().sentence());
    reportSummary.setTimestamp(now.plusSeconds(60)); // Different timestamp to verify mapping
    reportSummary.setUpdateSource(dbo);

    var contactInfo = new ContactInfoDbo();
    contactInfo.setPhoneCountryCode(1);
    contactInfo.setPhoneAreaCode(307);
    contactInfo.setPhoneNumber(faker.phoneNumber().subscriberNumber(7));
    reportSummary.setContactInfo(contactInfo);

    dbo.setReportSummary(reportSummary);

    // When
    RoadEventUpdateSourceGetDto dto = mapper.toGetDto(dbo);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getId()).isEqualTo(dbo.getId());
    assertThat(dto.getRequestId()).isEqualTo(dbo.getRequestId().toString());
    assertThat(dto.getSourceType()).isEqualTo(dbo.getSourceType());
    assertThat(dto.getCreatedAt()).isEqualTo(dbo.getCreatedAt());

    // Verify ReportSummary mapping including timestamp
    assertThat(dto.getReportSummary()).isNotNull();
    assertThat(dto.getReportSummary().getId()).isEqualTo(reportSummary.getId());
    assertThat(dto.getReportSummary().getName()).isEqualTo(reportSummary.getName());
    assertThat(dto.getReportSummary().getDescription()).isEqualTo(reportSummary.getDescription());
    assertThat(dto.getReportSummary().getTimestamp()).isEqualTo(reportSummary.getTimestamp());

    // Verify ContactInfo mapping
    assertThat(dto.getReportSummary().getContactInfo()).isNotNull();
    assertThat(dto.getReportSummary().getContactInfo().getPhoneCountryCode())
        .isEqualTo(contactInfo.getPhoneCountryCode());
    assertThat(dto.getReportSummary().getContactInfo().getPhoneAreaCode())
        .isEqualTo(contactInfo.getPhoneAreaCode());
    assertThat(dto.getReportSummary().getContactInfo().getPhoneNumber())
        .isEqualTo(contactInfo.getPhoneNumber());

    // Verify other summaries are null for this source type
    assertThat(dto.getRecordingSummary()).isNull();
    assertThat(dto.getFieldDeviceSummaries()).isEmpty();
  }

  @Test
  void toGetDto_shouldMapRecordingSummaryWithTimestamp() {
    // Given
    var dbo = new RoadEventUpdateSourceDbo();
    dbo.setId(faker.number().randomNumber());
    dbo.setRequestId(faker.number().randomNumber());
    dbo.setSourceType(UpdateSourceType.RECORDING_SUMMARY);
    var now = Instant.now();
    dbo.setCreatedAt(now);

    // Create a RecordingSummary with timestamp to test mapping
    var recordingSummary = new RecordingSummaryDbo();
    recordingSummary.setId(faker.number().randomNumber());
    recordingSummary.setExternalRecordingId(faker.number().randomNumber());
    recordingSummary.setName(faker.name().title());
    recordingSummary.setDescription(faker.lorem().sentence());
    recordingSummary.setTimestamp(now.plusSeconds(120)); // Different timestamp to verify mapping
    recordingSummary.setUpdateSource(dbo);

    var contactInfo = new ContactInfoDbo();
    contactInfo.setPhoneCountryCode(1);
    contactInfo.setPhoneAreaCode(307);
    contactInfo.setPhoneNumber(faker.phoneNumber().subscriberNumber(7));
    recordingSummary.setContactInfo(contactInfo);

    dbo.setRecordingSummary(recordingSummary);

    // When
    RoadEventUpdateSourceGetDto dto = mapper.toGetDto(dbo);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getId()).isEqualTo(dbo.getId());
    assertThat(dto.getRequestId()).isEqualTo(dbo.getRequestId().toString());
    assertThat(dto.getSourceType()).isEqualTo(dbo.getSourceType());
    assertThat(dto.getCreatedAt()).isEqualTo(dbo.getCreatedAt());

    // Verify RecordingSummary mapping including timestamp
    assertThat(dto.getRecordingSummary()).isNotNull();
    assertThat(dto.getRecordingSummary().getId()).isEqualTo(recordingSummary.getId());
    assertThat(dto.getRecordingSummary().getName()).isEqualTo(recordingSummary.getName());
    assertThat(dto.getRecordingSummary().getDescription())
        .isEqualTo(recordingSummary.getDescription());
    assertThat(dto.getRecordingSummary().getTimestamp()).isEqualTo(recordingSummary.getTimestamp());

    // Verify ContactInfo mapping
    assertThat(dto.getRecordingSummary().getContactInfo()).isNotNull();
    assertThat(dto.getRecordingSummary().getContactInfo().getPhoneCountryCode())
        .isEqualTo(contactInfo.getPhoneCountryCode());
    assertThat(dto.getRecordingSummary().getContactInfo().getPhoneAreaCode())
        .isEqualTo(contactInfo.getPhoneAreaCode());
    assertThat(dto.getRecordingSummary().getContactInfo().getPhoneNumber())
        .isEqualTo(contactInfo.getPhoneNumber());

    // Verify other summaries are null for this source type
    assertThat(dto.getReportSummary()).isNull();
    assertThat(dto.getFieldDeviceSummaries()).isEmpty();
  }

  @Test
  void toGetDto_shouldMapFieldDeviceSummariesWithTimestamps() {
    // Given
    var dbo = new RoadEventUpdateSourceDbo();
    dbo.setId(faker.number().randomNumber());
    dbo.setRequestId(faker.number().randomNumber());
    dbo.setSourceType(UpdateSourceType.FIELD_DEVICE_SUMMARIES);
    var now = Instant.now();
    dbo.setCreatedAt(now);

    // Create FieldDeviceSummaries with timestamps
    var device1 = new FieldDeviceSummaryDbo();
    device1.setId(faker.number().randomNumber());
    device1.setExternalDeviceId(faker.number().randomNumber());
    device1.setUpdateDate(now.plusSeconds(30));
    device1.setUpdateSource(dbo);

    var device2 = new FieldDeviceSummaryDbo();
    device2.setId(faker.number().randomNumber());
    device2.setExternalDeviceId(faker.number().randomNumber());
    device2.setUpdateDate(now.plusSeconds(90));
    device2.setUpdateSource(dbo);

    dbo.getFieldDeviceSummaries().add(device1);
    dbo.getFieldDeviceSummaries().add(device2);

    // When
    RoadEventUpdateSourceGetDto dto = mapper.toGetDto(dbo);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getId()).isEqualTo(dbo.getId());
    assertThat(dto.getRequestId()).isEqualTo(dbo.getRequestId().toString());
    assertThat(dto.getSourceType()).isEqualTo(dbo.getSourceType());
    assertThat(dto.getCreatedAt()).isEqualTo(dbo.getCreatedAt());

    // Verify FieldDeviceSummaries mapping including timestamps
    assertThat(dto.getFieldDeviceSummaries()).hasSize(2);

    var mappedDevice1 =
        dto.getFieldDeviceSummaries().stream()
            .filter(device -> device.getExternalDeviceId().equals(device1.getExternalDeviceId()))
            .findFirst()
            .orElseThrow();
    assertThat(mappedDevice1.getId()).isEqualTo(device1.getId());
    assertThat(mappedDevice1.getUpdateDate()).isEqualTo(device1.getUpdateDate());

    var mappedDevice2 =
        dto.getFieldDeviceSummaries().stream()
            .filter(device -> device.getExternalDeviceId().equals(device2.getExternalDeviceId()))
            .findFirst()
            .orElseThrow();
    assertThat(mappedDevice2.getId()).isEqualTo(device2.getId());
    assertThat(mappedDevice2.getUpdateDate()).isEqualTo(device2.getUpdateDate());

    // Verify other summaries are null for this source type
    assertThat(dto.getReportSummary()).isNull();
    assertThat(dto.getRecordingSummary()).isNull();
  }

  @Test
  void toGetDto_shouldHandleNull() {
    // When
    RoadEventUpdateSourceGetDto dto = mapper.toGetDto(null);

    // Then
    assertThat(dto).isNull();
  }
}
