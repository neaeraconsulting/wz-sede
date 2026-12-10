package wyo.dot.conadmin.ipd_project;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IpdProjectService {
  List<IpdProjectDbo> getAll();

  Page<IpdProjectDbo> searchByProjectName(String name, Pageable pageable);
}
