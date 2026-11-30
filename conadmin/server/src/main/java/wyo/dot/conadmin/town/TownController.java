package wyo.dot.conadmin.town;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.town.service.TownGetDto;
import wyo.dot.conadmin.town.service.TownMapper;
import wyo.dot.conadmin.town.service.TownService;

@RestController
@RequestMapping("/api/towns")
@RequiredArgsConstructor
public class TownController {
  private final TownMapper townMapper;
  private final TownService townService;

  @GetMapping
  @Operation(
      summary = "List all towns with optional search",
      operationId = "listTowns",
      description = "List all towns with optional search by name")
  public Page<TownGetDto> list(
      @PageableDefault(page = 0, size = 20) Pageable pageable,
      @RequestParam(required = false) String term) {
    return townService.searchTowns(term, pageable).map(townMapper::toDto);
  }
}
