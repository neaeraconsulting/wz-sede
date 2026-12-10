package wyo.dot.conadmin.notification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import wyo.dot.conadmin.field_device.FieldDeviceRepository;
import wyo.dot.conadmin.util.FieldDeviceDboFixtures;

@ExtendWith(MockitoExtension.class)
class UnassignedFieldDeviceScheduledTaskTest {

  @Mock private FieldDeviceRepository fieldDeviceRepository;
  @Mock private NotificationService notificationService;
  @InjectMocks private UnassignedFieldDeviceScheduledTask scheduledTask;

  @Test
  void shouldSendDigestNotificationWhenUnassignedDevicesExist() {
    var device1 = FieldDeviceDboFixtures.buildFakeFieldDevice();
    var device2 = FieldDeviceDboFixtures.buildFakeFieldDevice();

    when(fieldDeviceRepository.findUnassignedDevices(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(device1, device2)));

    scheduledTask.checkUnassignedFieldDevices();

    verify(notificationService).notify(any(UnassignedFieldDevicesDigestNotification.class));
  }

  @Test
  void shouldNotSendNotificationWhenNoUnassignedDevices() {
    when(fieldDeviceRepository.findUnassignedDevices(any(Pageable.class)))
        .thenReturn(new PageImpl<>(Collections.emptyList()));

    scheduledTask.checkUnassignedFieldDevices();

    verify(notificationService, never()).notify(any());
  }

  @Test
  void shouldContinueAfterNotificationFailure() {
    var device = FieldDeviceDboFixtures.buildFakeFieldDevice();

    when(fieldDeviceRepository.findUnassignedDevices(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(device)));
    doThrow(new RuntimeException("task service error"))
        .when(notificationService)
        .notify(any(UnassignedFieldDevicesDigestNotification.class));

    scheduledTask.checkUnassignedFieldDevices();

    verify(notificationService).notify(any(UnassignedFieldDevicesDigestNotification.class));
  }
}
