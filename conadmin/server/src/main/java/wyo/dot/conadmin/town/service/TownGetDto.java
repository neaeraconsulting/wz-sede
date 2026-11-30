package wyo.dot.conadmin.town.service;

import java.io.Serializable;
import lombok.Value;

/**
 * DTO for {@link wyo.dot.conadmin.town.repo.TownDbo}
 */
@Value
public class TownGetDto implements Serializable {
  Long id;
  String name;
}
