package wyo.dot.conadmin.project.service;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
  Page<ProjectGetDto> getAll(
      Pageable pageable,
      boolean withoutRoadEvent,
      String search,
      List<Integer> districtIds,
      List<String> statuses,
      List<String> workZoneTypes);

  ProjectGetDto add(@Valid ProjectPutDto request);

  ProjectGetDto getById(Long id);

  ProjectGetDto update(@Valid ProjectPutDto request);

  void delete(Long id);

  boolean existsById(long projectId);
}
