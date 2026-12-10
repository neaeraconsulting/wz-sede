package wyo.dot.conadmin.delay;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2;

@Repository
public interface DelayRepository extends JpaRepository<DelayChoicesV2, BigDecimal> {

  List<DelayChoicesV2> findAllByEnabledTrueOrderBySortOrderAsc();
}
