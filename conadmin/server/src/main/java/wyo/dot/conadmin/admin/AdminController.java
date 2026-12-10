package wyo.dot.conadmin.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.notification.ProjectMilestoneScheduledTask;

@Validated
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

  private final ProjectMilestoneScheduledTask projectMilestoneScheduledTask;
  private final Environment environment;
  private final MessageRegenService messageRegenService;

  @PostMapping("/trigger-project-milestones")
  public ResponseEntity<String> triggerMilestoneCheck() {
    projectMilestoneScheduledTask.checkProjectMilestones();
    return ResponseEntity.ok("Project milestone check triggered successfully");
  }

  @GetMapping("/mode")
  public ResponseEntity<AppModeDto> getAppMode() {
    boolean readOnly = environment.acceptsProfiles(Profiles.of("read-only"));
    return ResponseEntity.ok(new AppModeDto(readOnly));
  }

  @Operation(
      summary = "Trigger message regeneration",
      description =
          "Queues regeneration of Kafka messages for all projects and road events that changed"
              + " within the given date range. The operation runs asynchronously; a 202 response"
              + " means the request was accepted, not that regeneration is complete."
              + " The date range cannot exceed 90 days.")
  @ApiResponse(responseCode = "200", description = "Regeneration request completed without error")
  @ApiResponse(
      responseCode = "400",
      description = "Invalid request: missing fields, start is after end, or range exceeds 90 days")
  @ResponseStatus(HttpStatus.OK)
  @PostMapping("/trigger-message-regen")
  public void triggerMessageRegen(@Valid @RequestBody MessageRegenRequest request) {
    messageRegenService.triggerRegen(request.start(), request.end());
  }
}
