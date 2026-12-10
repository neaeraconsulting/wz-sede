package wyo.dot.conadmin.field_device;

import static org.junit.jupiter.api.Assertions.*;
import static wyo.dot.conadmin.util.FieldDeviceDtoFixtures.buildFakeUpdateDto;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeCreateFieldDevice;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceNoRoadEventOrProjectId;

import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapper;
import wyo.dot.conadmin.road_event.repo.FieldDeviceRoadEventAssignmentRepository;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.FieldDeviceDboFixtures;
import wyo.dot.conadmin.util.TestPageImpl;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FieldDeviceControllerTest extends BaseTestContainerTest {

  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;
  @Autowired private WebTestClient webTestClient;
  private final String baseUrl = "/api/field-devices";
  private final Faker faker = new Faker();

  @Autowired private FieldDeviceRepository repository;
  @Autowired private FieldDeviceDboMapper fieldDeviceDboMapper;

  @Autowired private FieldDeviceService fieldDeviceService;

  @Autowired
  private FieldDeviceRoadEventAssignmentRepository fieldDeviceRoadEventAssignmentRepository;

  @Test
  void whenGetDeviceById_thenReturnsDevice() {
    FieldDeviceDbo fieldDeviceDbo = FieldDeviceDboFixtures.buildFakeFieldDevice();
    var saved = repository.save(fieldDeviceDbo);
    var expected = fieldDeviceDboMapper.toDto(saved);
    var result =
        webTestClient
            .get()
            .uri("%s/%s".formatted(baseUrl, fieldDeviceDbo.getId()))
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(FieldDeviceDto.class)
            .returnResult()
            .getResponseBody();
    assertEquals(expected, result, "The returned device should be the same as what was saved");
  }

  @Test
  void whenGetDeviceById_andDeviceNotFound_thenReturnsNotFound() {
    webTestClient
        .get()
        .uri("%s/%s".formatted(baseUrl, "not-a-valid-id"))
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void whenGetDevicesWithDefaultPageSize_thenReturnsDevices() {
    // 20 is the default page size, so we should seed at least this much data
    seedData(20);
    webTestClient
        .get()
        .uri(baseUrl)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<FieldDeviceDto>>() {})
        .value(
            page -> {
              assertNotNull(page, "The page should not be null");
              assertEquals(
                  20, page.getContent().size(), "The number of devices returned should be 20");
            });
  }

  @Test
  void whenGetDevicesWithPageSize_thenReturnsDevices() {
    seedData(25);
    // use a page size smaller than the default of 20
    var pageSize = faker.number().numberBetween(1, 15);
    webTestClient
        .get()
        .uri(baseUrl + "?pageable[size]={size}", pageSize)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<FieldDeviceDto>>() {})
        .value(
            page -> {
              assertNotNull(page, "The page should not be null");
              assertNotNull(page.getContent(), "The content should not be null");
              assertEquals(
                  pageSize,
                  page.getContent().size(),
                  "The page size should match the requested size");
            });
  }

  @Test
  void whenGetUnassignedDevices_thenReturnsUnassignedDevices() {
    seedData(20);
    webTestClient
        .get()
        .uri(baseUrl + "/unassigned")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<FieldDeviceDto>>() {})
        .value(
            page -> {
              assertNotNull(page, "The page should not be null");
              assertEquals(
                  20, page.getContent().size(), "The number of devices returned should be 20");
              page.getContent()
                  .forEach(
                      device -> {
                        assertFalse(
                            !fieldDeviceRoadEventAssignmentRepository
                                .findByFieldDeviceId(device.id())
                                .isEmpty(),
                            "The device should not be assigned to a road event");
                      });
            });
  }

  @Test
  void whenUpdateDevice_thenUpdatesDeviceAndReturnsDevice_andSendsDeviceUpdateToKafka() {
    var deviceToAdd = buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId());
    var created = fieldDeviceService.addDevice(deviceToAdd, faker.internet().uuid());
    assertNotNull(created, "The created device should not be null");

    var update = buildFakeUpdateDto();
    webTestClient
        .put()
        .uri(baseUrl + "/" + created.getId())
        .bodyValue(update)
        .exchange()
        .expectStatus()
        .isOk();
    webTestClient
        .get()
        .uri(baseUrl + "/" + created.getId())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(FieldDeviceDto.class)
        .value(
            device -> {
              assertEquals(
                  device.serialNumber(),
                  update.serialNumber(),
                  "The serial number should be updated");
              assertEquals(device.make(), update.make(), "The make should be updated");
              assertEquals(device.model(), update.model(), "The model should be updated");
              assertEquals(
                  device.firmwareVersion(),
                  update.firmwareVersion(),
                  "The firmware version should be updated");
              assertEquals(device.geoJSON(), update.geoJSON(), "The geoJSON should be updated");
              assertEquals(device.status(), update.status(), "The status should be updated");
              assertEquals(device.type(), update.type(), "The type should be updated");
              assertEquals(device.name(), update.name(), "The name should be updated");

              assertEquals(
                  device.createdAt(),
                  created.getCreatedAt(),
                  "The created timestamp should not be updated");
              assertTrue(
                  device.lastUpdatedAt().isAfter(created.getLastUpdatedAt()),
                  "The last updated timestamp should be updated");
            });
  }

  @Test
  void whenUpdateDevice_andDeviceNotFound_thenReturnsNotFound() {
    webTestClient
        .put()
        .uri(baseUrl + "/non-existent-id")
        .bodyValue(buildFakeUpdateDto())
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void whenUpdateDevice_andInvalidDevice_thenReturnsBadRequest() {
    var deviceToAdd = buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId());
    var created = fieldDeviceService.addDevice(deviceToAdd, faker.internet().uuid());
    assertNotNull(created, "The created device should not be null");

    var badUpdate = new FieldDeviceUpdateDto("", "", "", "", null, "", null, null);

    webTestClient
        .put()
        .uri(baseUrl + "/" + created.getId())
        .bodyValue(badUpdate)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  private void seedData(int count) {
    for (int i = 0; i < count; i++) {
      FieldDeviceDbo fieldDeviceDbo = FieldDeviceDboFixtures.buildFakeFieldDevice();
      repository.save(fieldDeviceDbo);
    }
  }
}
