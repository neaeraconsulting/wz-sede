package wyo.dot.conadmin.contractor;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.mappers.ContractorMapper;

@RestController
@RequestMapping("/api/contractors")
@RequiredArgsConstructor
public class ContractorController {
  private final ContractorMapper contractorMapper;
  private final ContractorService contractorService;

  @GetMapping
  @Operation(
      summary = "List all active contractor choices, optionally filtered by name",
      operationId = "listContractors")
  public Page<ContractorGetDto> list(
      @RequestParam(required = false) String name,
      @PageableDefault(size = 20, page = 0) Pageable pageable) {
    return contractorService
        .searchActiveContractors(name, pageable)
        .map(contractorMapper::entityToGetDto);
  }

  @GetMapping(path = "/{id}")
  @Operation(summary = "Get contractor choice by id", operationId = "getContractorChoiceById")
  public ContractorGetDto getContractorById(@PositiveOrZero @PathVariable Integer id) {
    return contractorMapper.entityToGetDto(contractorService.getContractorChoiceById(id));
  }
}
