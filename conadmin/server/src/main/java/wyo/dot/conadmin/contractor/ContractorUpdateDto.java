package wyo.dot.conadmin.contractor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import java.io.Serializable;
import lombok.Data;

/**
 * DTO for {@link ContractorChoiceDbo}
 */
@Data
public class ContractorUpdateDto implements Serializable {
  @NotEmpty @PositiveOrZero Integer id;
  @NotEmpty boolean active;
  @NotEmpty String name;
  @NotEmpty String addr1;
  String addr2;
  @NotEmpty String city;
  @NotEmpty String state;
  @NotEmpty String zip;
  @NotEmpty String phone;
}
