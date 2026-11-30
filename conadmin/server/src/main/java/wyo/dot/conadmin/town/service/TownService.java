package wyo.dot.conadmin.town.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import wyo.dot.conadmin.town.repo.TownDbo;

public interface TownService {
  Page<TownDbo> searchTowns(String term, Pageable pageable);
}
