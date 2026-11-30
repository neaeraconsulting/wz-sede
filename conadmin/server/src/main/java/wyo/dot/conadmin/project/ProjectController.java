package wyo.dot.conadmin.project;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.project.service.ProjectGetDto;
import wyo.dot.conadmin.project.service.ProjectPutDto;
import wyo.dot.conadmin.project.service.ProjectService;

@Slf4j
@RestController
@RequestMapping(path = "/api/projects")
@RequiredArgsConstructor
public class ProjectController {

  private final ProjectService projectService;

  @GetMapping
  @Operation(
      summary = "List all projects",
      description =
          "Returns a list of all projects with support for pagination, sorting, and search. ",
      operationId = "listProjects")
  public Page<ProjectGetDto> list(
      @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
      @RequestParam(defaultValue = "false") boolean withoutRoadEvent,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) List<Integer> districtIds,
      @RequestParam(required = false) List<String> statuses,
      @RequestParam(required = false) List<String> workZoneTypes) {
    return projectService.getAll(
        pageable, withoutRoadEvent, search, districtIds, statuses, workZoneTypes);
  }

  @GetMapping("/{id}")
  @Operation(
      summary = "Get project by id",
      description = "Returns a project by id.",
      operationId = "getProjectById")
  public ProjectGetDto getById(@Valid @PathVariable @PositiveOrZero Long id) {
    return projectService.getById(id);
  }

  @PostMapping
  @Operation(
      summary = "Add a new project",
      description = "Adds a new project to the database.",
      operationId = "addProject")
  public ProjectGetDto add(@Valid @RequestBody ProjectPutDto request) {
    return projectService.add(request);
  }

  @PutMapping
  @Operation(
      summary = "Update a project",
      description = "Updates a project in the database.",
      operationId = "updateProject")
  public ProjectGetDto update(@Valid @RequestBody ProjectPutDto request) {
    log.info("Received request to update project with key: {}", request.getId());
    return projectService.update(request);
  }

  @DeleteMapping("/{id}")
  @Operation(
      summary = "Delete a project",
      description = "Deletes a project from the database.",
      operationId = "deleteProject")
  public void delete(@PathVariable @Valid @PositiveOrZero Long id) {
    log.info("Deleting project with key: {}", id);
    projectService.delete(id);
  }
}
