package wyo.dot.conadmin.ipd_project;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IpdProjectServiceImpl implements IpdProjectService {
  private final IpdProjectRepository repo;

  @Override
  public List<IpdProjectDbo> getAll() {
    return repo.findAll();
  }

  @Override
  public Page<IpdProjectDbo> searchByProjectName(String name, Pageable pageable) {
    return repo.findByProjectNameContainingIgnoreCase(name, pageable);
  }
}
