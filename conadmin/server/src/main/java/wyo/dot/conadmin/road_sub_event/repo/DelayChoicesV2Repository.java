package wyo.dot.conadmin.road_sub_event.repo;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DelayChoicesV2Repository extends JpaRepository<DelayChoicesV2, BigDecimal> {}
