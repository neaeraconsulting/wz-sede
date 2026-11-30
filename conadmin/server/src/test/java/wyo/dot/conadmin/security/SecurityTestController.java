package wyo.dot.conadmin.security;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@TestComponent
@RestController
@RequestMapping("/api")
class SecurityTestController {

  @GetMapping("/test")
  String getValue() {
    return "ok";
  }

  @PostMapping("/test")
  String setValue() {
    return "ok";
  }

  @PostMapping("/admin/trigger-project-milestones")
  String runAdminAction() {
    return "ok";
  }
}
