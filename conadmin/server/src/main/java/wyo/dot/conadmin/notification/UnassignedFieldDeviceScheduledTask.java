package wyo.dot.conadmin.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnassignedFieldDeviceScheduledTask {

  private final FieldDeviceRepository fieldDeviceRepository;
  private final NotificationService notificationService;

  /**
   * Runs daily at 7:00 AM MT to send a task notification listing all unassigned field devices.
   */
  @Scheduled(cron = "0 0 7 * * *", zone = "America/Denver")
  public void checkUnassignedFieldDevices() {
    log.info("Starting daily unassigned field device check");

    List<FieldDeviceDbo> unassignedDevices =
        fieldDeviceRepository.findUnassignedDevices(Pageable.unpaged()).getContent();

    log.info("Found {} unassigned field devices", unassignedDevices.size());

    if (unassignedDevices.isEmpty()) {
      log.info("No unassigned field devices found, skipping notification");
      return;
    }

    try {
      notificationService.notify(new UnassignedFieldDevicesDigestNotification(unassignedDevices));
      log.info(
          "Submitted unassigned field device digest notification for {} devices",
          unassignedDevices.size());
    } catch (Exception e) {
      log.error("Failed to send unassigned field device digest notification", e);
    }

    log.info("Completed daily unassigned field device check");
  }
}
