package wyo.dot.conadmin.road_event.validation;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record ValidationResult(
    boolean valid, List<Long> invalidSubEventExternalIds, @Nullable String reason) {

  private static final ValidationResult PASS = new ValidationResult(true, List.of(), null);

  public static ValidationResult pass() {
    return PASS;
  }

  public static ValidationResult invalid(List<Long> invalidSubEventExternalIds, String reason) {
    return new ValidationResult(false, List.copyOf(invalidSubEventExternalIds), reason);
  }
}
