package wyo.dot.conadmin.admin;

import java.time.Instant;

public interface MessageRegenService {

  /**
   * Triggers asynchronous regeneration of Kafka messages for all projects and road events that
   * changed within the given date range. Projects and road events are resolved together so that
   * related records on both sides of each relationship are always included.
   *
   * @param start start of the date range (inclusive)
   * @param end end of the date range (inclusive)
   */
  void triggerRegen(Instant start, Instant end);
}
