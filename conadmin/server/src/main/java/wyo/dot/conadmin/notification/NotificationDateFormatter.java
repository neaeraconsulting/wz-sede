package wyo.dot.conadmin.notification;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Shared utility methods for task notifications.
 */
public class NotificationDateFormatter {

  private static final DateTimeFormatter DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("EEEE MMM dd, yyyy h:mm a").withZone(ZoneId.of("America/Denver"));

  /**
   * Formats a protobuf Timestamp to a readable date/time string.
   * Example: "Monday Jan 15, 2024 3:30 PM"
   */
  public static String formatTimestamp(com.google.protobuf.Timestamp timestamp) {
    Instant instant = Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
    return DATE_TIME_FORMATTER.format(instant);
  }

  /**
   * Formats a date string in yyyyMMdd format to MM/dd/yyyy.
   * Example: "20240115" -> "01/15/2024"
   */
  public static String formatDate(String yyyyMMdd) {
    if (yyyyMMdd == null || yyyyMMdd.length() != 8) {
      return yyyyMMdd;
    }

    try {
      String year = yyyyMMdd.substring(0, 4);
      String month = yyyyMMdd.substring(4, 6);
      String day = yyyyMMdd.substring(6, 8);
      return String.format("%s/%s/%s", month, day, year);
    } catch (Exception e) {
      return yyyyMMdd;
    }
  }
}
