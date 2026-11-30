package wyo.dot.conadmin.delay;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delays")
@RequiredArgsConstructor
public class DelayController {

  private final DelayService delayService;

  @GetMapping
  @Operation(summary = "List all enabled delay choices", operationId = "listDelays")
  public List<DelayGetDto> list() {
    return delayService.getAllEnabled();
  }
}
