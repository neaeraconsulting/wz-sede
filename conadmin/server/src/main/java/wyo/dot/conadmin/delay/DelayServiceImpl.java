package wyo.dot.conadmin.delay;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DelayServiceImpl implements DelayService {

  private final DelayRepository delayRepository;
  private final DelayMapper delayMapper;

  @Override
  public List<DelayGetDto> getAllEnabled() {
    var delays = delayRepository.findAllByEnabledTrueOrderBySortOrderAsc();
    return delayMapper.toDtos(delays);
  }
}
