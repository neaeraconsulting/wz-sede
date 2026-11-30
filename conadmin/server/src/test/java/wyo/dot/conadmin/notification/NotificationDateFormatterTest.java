package wyo.dot.conadmin.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.util.CommonProtoFixtures;

class NotificationDateFormatterTest {

  @Test
  @DisplayName("formatTimestamp() should render without error")
  void formatTimestamp_rendersWithoutError() {
    // Arrange
    var timestamp = CommonProtoFixtures.buildFakeTimestamp(Instant.now().getEpochSecond());

    // Act
    String formatted = NotificationDateFormatter.formatTimestamp(timestamp);

    // Assert
    assertNotNull(formatted);
    assertFalse(formatted.isEmpty());
  }

  @Test
  @DisplayName("formatDate() should render without error for valid date")
  void formatDate_validDate_rendersWithoutError() {
    // Arrange
    String date = "20240115";

    // Act
    String formatted = NotificationDateFormatter.formatDate(date);

    // Assert
    assertNotNull(formatted);
    assertEquals("01/15/2024", formatted);
  }

  @Test
  @DisplayName("formatDate() should handle null date")
  void formatDate_nullDate_returnsNull() {
    // Act
    String formatted = NotificationDateFormatter.formatDate(null);

    // Assert
    assertNull(formatted);
  }

  @Test
  @DisplayName("formatDate() should handle invalid date format")
  void formatDate_invalidFormat_returnsOriginal() {
    // Arrange
    String invalidDate = "invalid";

    // Act
    String formatted = NotificationDateFormatter.formatDate(invalidDate);

    // Assert
    assertEquals(invalidDate, formatted);
  }
}
