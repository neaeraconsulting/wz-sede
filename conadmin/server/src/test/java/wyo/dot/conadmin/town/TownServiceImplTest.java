package wyo.dot.conadmin.town;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import wyo.dot.conadmin.town.repo.TownRepository;
import wyo.dot.conadmin.town.service.TownService;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.TownFixtures;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class TownServiceImplTest extends BaseTestContainerTest {

  @Autowired private TownService townService;
  @Autowired private TownRepository townRepository;

  @Test
  void whenSearchingTowns_thenShouldReturnTowns() {
    var towns =
        List.of(
            TownFixtures.buildFakeTownDbo(),
            TownFixtures.buildFakeTownDbo(),
            TownFixtures.buildFakeTownDbo());
    townRepository.saveAll(towns);
    var count = townRepository.count();
    var townResults = townService.searchTowns(null, Pageable.ofSize((int) count));
    assertNotNull(townResults);
    assertEquals(townResults.getTotalElements(), count, "Should return correct number of towns");
  }

  @Test
  void whenSearchingTownsWithTerm_thenShouldReturnMatchingTowns() {
    var uuid = UUID.randomUUID().toString();
    var towns =
        List.of(
            TownFixtures.buildFakeTownDbo(uuid + "-1"),
            TownFixtures.buildFakeTownDbo(uuid + "-2"),
            TownFixtures.buildFakeTownDbo(uuid + "-3"));
    townRepository.saveAll(towns);

    var results = townService.searchTowns(uuid, Pageable.ofSize(20));
    assertNotNull(results);
    assertTrue(results.getTotalElements() >= 3, "Should find at least three matching towns");
    assertTrue(
        results.getContent().stream().allMatch(town -> town.getName().toLowerCase().contains(uuid)),
        "All results should contain search term");
  }
}
