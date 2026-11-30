package wyo.dot.conadmin.ipd_project;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ipd-projects")
@RequiredArgsConstructor
public class IpdProjectController {
  private final IpdProjectService service;

  @GetMapping(produces = "application/json")
  @Operation(
      summary = "List IPD projects",
      description =
          "Returns a list of ipd construction projects with sorting, filtering, and pagination.",
      operationId = "listIpdProjects")
  public Page<IpdProjectDbo> list(
      @PageableDefault(page = 0, size = 20, sort = "projectName", direction = Sort.Direction.ASC)
          Pageable pageable,
      @RequestParam(defaultValue = "") String name) {
    return service.searchByProjectName(name, pageable);
  }
}
