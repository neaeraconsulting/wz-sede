package wyo.dot.conadmin.town.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.town.repo.TownDbo;
import wyo.dot.conadmin.town.repo.TownRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class TownServiceImpl implements TownService {
  private final TownRepository townRepository;

  @Override
  public Page<TownDbo> searchTowns(String term, Pageable pageable) {
    return townRepository.search(term, pageable);
  }
}
